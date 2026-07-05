package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.format.DateTimeFormatter;

/** Advice detail screen. */
public class AdviceDetailPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JButton backButton;

    public AdviceDetailPanel(CourseEnrollment enrollment) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        backButton = UiTheme.secondaryButton("Back to My Courses");

        add(UiLayout.pageHeader(
                "Enrollment Details",
                "Detailed milestone and learning recommendations for this course.",
                backButton
        ), BorderLayout.NORTH);
        add(createBody(enrollment), BorderLayout.CENTER);
    }

    private JPanel createBody(CourseEnrollment enrollment) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 90, 24, 90));

        JPanel card = new WidthTrackingPanel();
        UiTheme.applyCardStyle(card);

        JPanel meta = new JPanel(new GridLayout(2, 2, 14, 6));
        meta.setBackground(new Color(250, 250, 250));
        meta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 235, 235)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        meta.add(createMetaLabel("Date: " + enrollment.getEnrolledAt().format(DATE_FORMAT)));
        meta.add(createMetaLabel("Skill Domain: " + enrollment.getCategory()));
        meta.add(createMetaLabel("Level: " + enrollment.getLevel()));
        meta.add(createMetaLabel("Status: " + enrollment.getStatus()));

        JLabel summaryTitle = createSectionTitle("Milestone Summary");
        JTextArea summary = createAdviceTextArea(enrollment.getMilestoneMessage(), UiTheme.TEXT_DARK);

        JLabel detailsTitle = createSectionTitle("Recommendation Details");
        JTextArea details = createAdviceTextArea(enrollment.getRecommendationDetails(), UiTheme.TEXT_MUTED);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        content.add(summaryTitle);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(createTextWrapper(summary));
        content.add(Box.createRigidArea(new Dimension(0, 18)));
        content.add(detailsTitle);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(createTextWrapper(details));

        card.add(meta, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.getViewport().setOpaque(false);
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.BODY_FONT.deriveFont(Font.BOLD, 16f));
        label.setForeground(UiTheme.TEXT_DARK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createMetaLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.BODY_FONT);
        label.setForeground(UiTheme.TEXT_DARK);
        return label;
    }

    private JTextArea createAdviceTextArea(String text, Color foreground) {
        String safeText = text == null ? "" : text;
        JTextArea textArea = new JTextArea(safeText);
        textArea.setFont(UiTheme.BODY_FONT);
        textArea.setForeground(foreground);
        textArea.setOpaque(false);
        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setColumns(1);
        textArea.setRows(estimateRows(safeText));
        textArea.setAlignmentX(LEFT_ALIGNMENT);
        textArea.setBorder(BorderFactory.createEmptyBorder());
        textArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, textArea.getPreferredSize().height));
        return textArea;
    }

    private JPanel createTextWrapper(JTextArea textArea) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, textArea.getPreferredSize().height));
        panel.add(textArea, BorderLayout.CENTER);
        return panel;
    }

    private int estimateRows(String text) {
        int explicitLines = text.isBlank() ? 1 : text.split("\\R", -1).length;
        int wrappedLines = Math.max(0, text.length() / 92);
        return Math.max(2, explicitLines + wrappedLines + 1);
    }

    public JButton getBackButton() {
        return backButton;
    }

    private static class WidthTrackingPanel extends JPanel implements Scrollable {

        WidthTrackingPanel() {
            super(new BorderLayout(14, 14));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 14;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(14, visibleRect.height - 14);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
