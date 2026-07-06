package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

/** Lecturer home with links to catalog editing, materials, and student data. */
public class LecturerDashboardPanel extends JPanel {

    private final AlumniPerformanceListPanel alumniPerformancePanel;
    private JButton courseCatalogEntryButton;
    private JButton learningMaterialsEntryButton;
    private JButton studentDataEntryButton;
    private JButton refreshButton;
    private JButton logoutButton;
    private JLabel registeredAlumniLabel;
    private JLabel categoryContentScopeLabel;
    private JComboBox<String> assignedCourseComboBox;

    public LecturerDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        logoutButton = UiLayout.compactActionButton("Logout");
        alumniPerformancePanel = new AlumniPerformanceListPanel();

        add(UiLayout.pageHeader(
                "Lecturer Dashboard",
                "Manage course materials and review alumni learning data for your assigned course.",
                logoutButton
        ), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(18, 18));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        refreshButton = UiTheme.secondaryButton("Refresh Data");

        registeredAlumniLabel = UiTheme.mutedLabel("Registered alumni: -");
        categoryContentScopeLabel = UiTheme.mutedLabel("Assigned course: -");
        assignedCourseComboBox = new JComboBox<>();
        UiTheme.styleComboBox(assignedCourseComboBox);
        assignedCourseComboBox.setVisible(false);

        JPanel summary = new JPanel(new GridLayout(3, 1, 0, 4));
        summary.setOpaque(false);
        summary.add(registeredAlumniLabel);
        summary.add(categoryContentScopeLabel);
        summary.add(assignedCourseComboBox);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(summary, BorderLayout.CENTER);
        top.add(refreshButton, BorderLayout.EAST);
        wrapper.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setOpaque(false);
        content.add(createManagementEntryPanel(), BorderLayout.NORTH);
        content.add(alumniPerformancePanel, BorderLayout.CENTER);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createManagementEntryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 18, 18));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 190));

        EntryActionCard catalogCard = EntryActionCard.standard(
                "Course Descriptions",
                "Review course numbers and edit alumni-facing course descriptions.",
                "Edit Descriptions"
        );
        EntryActionCard materialsCard = EntryActionCard.standard(
                "Learning Materials",
                "Edit study notes and resources for each course level.",
                "Edit Materials"
        );
        EntryActionCard studentsCard = EntryActionCard.standard(
                "Student Data",
                "View alumni enrollments, completion counts, and level-by-level progress.",
                "View Students"
        );
        courseCatalogEntryButton = catalogCard.actionButton();
        learningMaterialsEntryButton = materialsCard.actionButton();
        studentDataEntryButton = studentsCard.actionButton();

        panel.add(catalogCard.card());
        panel.add(materialsCard.card());
        panel.add(studentsCard.card());
        return panel;
    }

    public void setRegisteredAlumniSummary(String summary) {
        registeredAlumniLabel.setText(summary);
    }

    public void setCategoryContentScopeSummary(String summary) {
        categoryContentScopeLabel.setText(summary);
    }

    public void setAssignedCourseOptions(List<String> courses, String selectedCourse) {
        assignedCourseComboBox.removeAllItems();
        for (String course : courses) {
            assignedCourseComboBox.addItem(course);
        }
        assignedCourseComboBox.setVisible(courses.size() > 1);
        if (!courses.isEmpty()) {
            assignedCourseComboBox.setSelectedItem(
                    courses.stream()
                            .filter(course -> course.equalsIgnoreCase(selectedCourse))
                            .findFirst()
                            .orElse(courses.get(0))
            );
        }
    }

    public String getSelectedAssignedCourse() {
        Object selected = assignedCourseComboBox.getSelectedItem();
        return selected == null ? "" : selected.toString();
    }

    public JComboBox<String> getAssignedCourseComboBox() {
        return assignedCourseComboBox;
    }

    public void setAlumniEnrollments(List<CourseEnrollment> enrollments) {
        alumniPerformancePanel.setEnrollments(enrollments);
    }

    public JButton getCourseCatalogEntryButton() {
        return courseCatalogEntryButton;
    }

    public JButton getLearningMaterialsEntryButton() {
        return learningMaterialsEntryButton;
    }

    public JButton getStudentDataEntryButton() {
        return studentDataEntryButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }
}
