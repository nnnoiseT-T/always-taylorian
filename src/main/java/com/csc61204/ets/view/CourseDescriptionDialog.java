package com.csc61204.ets.view;

import com.csc61204.ets.model.Course;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Course description dialog. */
public final class CourseDescriptionDialog {

    private CourseDescriptionDialog() {
    }

    public static void show(Component parent, Course course, String lecturerName) {
        JDialog dialog = new JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(parent),
                "Course Details",
                Dialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.add(buildContent(course, lecturerName), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(UiTheme.primaryButton("Close"));
        JButton closeButton = (JButton) actions.getComponent(actions.getComponentCount() - 1);
        closeButton.addActionListener(event -> dialog.dispose());
        dialog.add(actions, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(520, 360));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static JPanel buildContent(Course course, String lecturerName) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        wrapper.setBackground(UiTheme.BACKGROUND);

        JPanel card = new JPanel(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(card);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 10));
        fields.setOpaque(false);
        fields.add(readOnlyField("Course Number", course.getId()));
        fields.add(readOnlyField("Course Name", course.getTitle()));
        fields.add(readOnlyField("Lecturer", lecturerName == null || lecturerName.isBlank() ? "Not assigned" : lecturerName));

        JTextArea descriptionArea = new JTextArea(course.getDescription());
        descriptionArea.setFont(UiTheme.BODY_FONT);
        descriptionArea.setForeground(UiTheme.TEXT_DARK);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        JPanel descriptionPanel = new JPanel(new BorderLayout(6, 6));
        descriptionPanel.setOpaque(false);
        descriptionPanel.add(UiTheme.sectionLabel("Course Description"), BorderLayout.NORTH);
        descriptionPanel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);

        card.add(fields, BorderLayout.NORTH);
        card.add(descriptionPanel, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private static JPanel readOnlyField(String labelText, String value) {
        JPanel panel = new JPanel(new BorderLayout(6, 4));
        panel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        JLabel valueLabel = new JLabel(value == null ? "" : value);
        valueLabel.setFont(UiTheme.BODY_FONT);
        valueLabel.setForeground(UiTheme.TEXT_DARK);
        panel.add(label, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }
}
