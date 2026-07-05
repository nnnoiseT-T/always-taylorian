package com.csc61204.ets.view;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.LearningPathResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** Displays browse or personalised course recommendations with register actions. */
public class LearningPathPanel extends JPanel {

    private final LearningPathResult learningPathResult;
    private final JButton enrollCourseButton;
    private final JButton backButton;
    private Course selectedCourse;
    private Consumer<Course> courseDetailsHandler;

    public LearningPathPanel(LearningPathResult learningPathResult) {
        this.learningPathResult = learningPathResult;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        enrollCourseButton = UiTheme.primaryButton("Enroll in Course");
        backButton = UiTheme.secondaryButton(
                learningPathResult.isPersonalizedPath() ? "Back to Learning Path" : "Back to Course Selection"
        );

        List<Course> displayedCourses = sortForDisplay(learningPathResult);
        if (displayedCourses.isEmpty()) {
            enrollCourseButton.setEnabled(false);
        } else {
            selectedCourse = displayedCourses.get(0);
        }

        add(UiLayout.pageHeader(
                learningPathResult.isPersonalizedPath() ? "Your Learning Path" : "Available Courses",
                buildHeaderSubtitle(learningPathResult)
        ), BorderLayout.NORTH);
        add(createContentPanel(learningPathResult, displayedCourses), BorderLayout.CENTER);
    }

    private String buildHeaderSubtitle(LearningPathResult learningPathResult) {
        if (learningPathResult.isPersonalizedPath()) {
            return "Strategy: " + learningPathResult.getStrategyName();
        }
        return "Skill Domain: " + learningPathResult.getSkillDomain()
                + " · Specific Skill: " + learningPathResult.getSkillFocus();
    }

    private List<Course> sortForDisplay(LearningPathResult learningPathResult) {
        List<Course> sorted = new ArrayList<>(learningPathResult.getRecommendedCourses());
        sorted.sort(Comparator
                .comparing((Course course) -> course.getLevel().ordinal())
                .thenComparing(Course::getSkillFocus)
                .thenComparing(Course::getTitle));
        return sorted;
    }

    private JPanel createContentPanel(LearningPathResult learningPathResult, List<Course> displayedCourses) {
        JPanel wrapperPanel = UiLayout.pageWrapper();

        JPanel card = new JPanel(new BorderLayout(0, 18));
        UiTheme.applyCardStyle(card);

        JPanel introPanel = new JPanel();
        introPanel.setLayout(new BoxLayout(introPanel, BoxLayout.Y_AXIS));
        introPanel.setOpaque(false);

        JLabel summaryLabel = new JLabel(learningPathResult.getSummaryMessage());
        summaryLabel.setFont(UiTheme.BODY_FONT);
        summaryLabel.setForeground(UiTheme.TEXT_DARK);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel listTitle = UiTheme.sectionLabel(
                learningPathResult.isPersonalizedPath() ? "Recommended Courses" : "All Courses"
        );
        listTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hintLabel = UiTheme.mutedLabel("Select one course below, then enroll. Use View Description on the right of each card for details.");
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        introPanel.add(summaryLabel);
        introPanel.add(Box.createVerticalStrut(14));
        introPanel.add(listTitle);
        introPanel.add(Box.createVerticalStrut(6));
        introPanel.add(hintLabel);

        JPanel courseListPanel = buildCourseListPanel(displayedCourses);
        JScrollPane scrollPane = new JScrollPane(courseListPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.SOFT_GREY));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setMinimumSize(new Dimension(520, 320));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(backButton);
        actionPanel.add(enrollCourseButton);

        card.add(introPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.SOUTH);

        wrapperPanel.add(card, BorderLayout.CENTER);
        return wrapperPanel;
    }

    private JPanel buildCourseListPanel(List<Course> displayedCourses) {
        JPanel listPanel = new JPanel(new GridBagLayout());
        listPanel.setOpaque(false);
        listPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        if (displayedCourses.isEmpty()) {
            JLabel emptyLabel = new JLabel("No courses are available to display.");
            emptyLabel.setFont(UiTheme.BODY_FONT);
            emptyLabel.setForeground(UiTheme.TEXT_MUTED);
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            listPanel.add(emptyLabel, constraints);
            return listPanel;
        }

        ButtonGroup selectionGroup = new ButtonGroup();
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 14, 0);

        for (int index = 0; index < displayedCourses.size(); index++) {
            Course course = displayedCourses.get(index);
            JRadioButton selector = new JRadioButton();
            selector.setOpaque(false);
            selector.addActionListener(event -> selectedCourse = course);
            selectionGroup.add(selector);
            if (index == 0) {
                selector.setSelected(true);
            }

            constraints.gridy = index;
            constraints.weighty = 0;
            listPanel.add(createCourseCard(course, selector), constraints);
        }

        constraints.gridy = displayedCourses.size();
        constraints.weighty = 1;
        listPanel.add(Box.createVerticalGlue(), constraints);
        return listPanel;
    }

    private JPanel createCourseCard(Course course, JRadioButton selector) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        UiTheme.applyListCardStyle(card);

        JLabel titleLabel = new JLabel(course.getTitle());
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        titleLabel.setForeground(UiTheme.TAYLORS_RED);

        String metaText = String.valueOf(course.getLevel());
        if (learningPathResult.isPersonalizedPath()) {
            metaText += "  •  " + course.getSkillFocus();
        }
        JLabel metaLabel = new JLabel(metaText);
        metaLabel.setFont(UiTheme.SMALL_FONT);
        metaLabel.setForeground(UiTheme.TEXT_MUTED);

        JPanel textColumn = new JPanel();
        textColumn.setLayout(new BoxLayout(textColumn, BoxLayout.Y_AXIS));
        textColumn.setOpaque(false);
        textColumn.add(titleLabel);
        textColumn.add(Box.createVerticalStrut(6));
        textColumn.add(metaLabel);
        textColumn.add(Box.createVerticalStrut(10));
        JLabel skillsLabel = new JLabel(toHtmlText(course.getSkillsTaught()));
        skillsLabel.setFont(UiTheme.BODY_FONT);
        skillsLabel.setForeground(UiTheme.TEXT_DARK);
        textColumn.add(skillsLabel);

        String reason = learningPathResult.getReasonForCourse(course);
        if (!reason.isBlank()) {
            JLabel reasonLabel = new JLabel("<html><div style='line-height:1.5;'><i>"
                    + reason + "</i></div></html>");
            reasonLabel.setFont(UiTheme.SMALL_FONT);
            reasonLabel.setForeground(UiTheme.TEXT_MUTED);
            textColumn.add(Box.createVerticalStrut(10));
            textColumn.add(reasonLabel);
        }

        card.add(selector, BorderLayout.WEST);
        card.add(textColumn, BorderLayout.CENTER);

        JButton descriptionButton = UiTheme.secondaryButton("View Description");
        descriptionButton.setPreferredSize(new Dimension(130, 34));
        descriptionButton.addActionListener(event -> {
            selector.setSelected(true);
            selectedCourse = course;
            if (courseDetailsHandler != null) {
                courseDetailsHandler.accept(course);
            }
        });

        JPanel actionColumn = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionColumn.setOpaque(false);
        actionColumn.add(descriptionButton);
        card.add(actionColumn, BorderLayout.EAST);
        return card;
    }

    public void setCourseDetailsHandler(Consumer<Course> courseDetailsHandler) {
        this.courseDetailsHandler = courseDetailsHandler;
    }

    private String toHtmlText(String text) {
        String safeText = text == null ? "" : text;
        return "<html><div style='line-height:1.5;'>"
                + safeText
                        .replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        .replace("\n", "<br/>")
                + "</div></html>";
    }

    public Course getSelectedCourse() {
        return selectedCourse;
    }

    public JButton getEnrollCourseButton() {
        return enrollCourseButton;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
