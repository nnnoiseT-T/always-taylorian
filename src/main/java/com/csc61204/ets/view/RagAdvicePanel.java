package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.service.LearningAdviceContextBuilder;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Function;

/** Panel for AI learning advice backed by SQLite retrieval and optional Gemini generation. */
public class RagAdvicePanel extends JPanel {

    private final List<CourseEnrollment> enrollments;
    private final Function<String, String> ragAdviceGenerator;
    private final JButton generateButton;
    private final JTextArea adviceTextArea;

    public RagAdvicePanel(List<CourseEnrollment> enrollments, Function<String, String> ragAdviceGenerator) {
        this.enrollments = enrollments == null ? List.of() : List.copyOf(enrollments);
        this.ragAdviceGenerator = ragAdviceGenerator;
        this.generateButton = UiTheme.primaryButton("Generate AI Learning Advice");
        this.adviceTextArea = createAdviceTextArea();

        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.sectionLabel("Personalised Learning Advice"), BorderLayout.WEST);
        generateButton.setPreferredSize(new Dimension(220, 34));
        header.add(generateButton, BorderLayout.EAST);

        JScrollPane adviceScroll = new JScrollPane(adviceTextArea);
        adviceScroll.setBorder(BorderFactory.createLineBorder(UiTheme.SOFT_GREY));
        adviceScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        adviceScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        adviceScroll.getVerticalScrollBar().setUnitIncrement(14);
        adviceScroll.setPreferredSize(new Dimension(0, 220));

        add(header, BorderLayout.NORTH);
        add(adviceScroll, BorderLayout.CENTER);

        generateButton.addActionListener(event -> generateAdviceAsync());
    }

    private JTextArea createAdviceTextArea() {
        JTextArea textArea = new JTextArea();
        textArea.setFont(UiTheme.BODY_FONT);
        textArea.setForeground(UiTheme.TEXT_DARK);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setRows(10);
        textArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return textArea;
    }

    private void generateAdviceAsync() {
        generateButton.setEnabled(false);
        setAdviceText("Retrieving your enrollment history and generating personalised advice...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                String fallbackAdvice = LearningAdviceContextBuilder.buildLocalFallbackAdvice(enrollments);
                return ragAdviceGenerator == null ? fallbackAdvice : ragAdviceGenerator.apply(fallbackAdvice);
            }

            @Override
            protected void done() {
                try {
                    setAdviceText(get());
                } catch (Exception exception) {
                    setAdviceText(LearningAdviceContextBuilder.buildLocalFallbackAdvice(enrollments)
                            + "\n\n[Unable to generate AI advice: "
                            + exception.getMessage()
                            + "]");
                } finally {
                    generateButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void setAdviceText(String text) {
        String safeText = text == null ? "" : text;
        adviceTextArea.setText(safeText);
        adviceTextArea.setCaretPosition(0);
    }
}
