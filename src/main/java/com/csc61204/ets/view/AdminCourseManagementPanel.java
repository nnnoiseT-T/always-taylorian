package com.csc61204.ets.view;

import com.csc61204.ets.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Admin form for creating and removing skill offerings and lecturers. */
public class AdminCourseManagementPanel extends JPanel {

    private JComboBox<String> courseDomainComboBox;
    private JTextField courseNameField;
    private JComboBox<LecturerOption> courseLecturerComboBox;
    private JButton backButton;
    private JButton addCourseButton;

    public AdminCourseManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        backButton = UiTheme.secondaryButton("Back to Admin Dashboard");
        add(UiLayout.pageHeader(
                "Course Management",
                "Add a course under a skill domain and assign a lecturer from that domain.",
                backButton
        ), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel formCard = new JPanel(new BorderLayout(8, 8));
        UiTheme.applyCompactCardStyle(formCard);
        JPanel form = new JPanel(new GridLayout(1, 3, 10, 8));
        form.setOpaque(false);
        courseDomainComboBox = new JComboBox<>();
        courseNameField = new JTextField();
        courseLecturerComboBox = new JComboBox<>();
        form.add(UiLayout.labelledField("Skill Domain", courseDomainComboBox, 30));
        form.add(UiLayout.labelledField("Course Name", courseNameField, 30));
        form.add(UiLayout.labelledField("Assigned Lecturer", courseLecturerComboBox, 30));
        addCourseButton = UiTheme.primaryButton("Add Course");
        addCourseButton.setPreferredSize(new Dimension(120, 30));
        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        formActions.setOpaque(false);
        formActions.add(addCourseButton);
        formCard.add(UiTheme.sectionLabel("Add Course"), BorderLayout.NORTH);
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(formActions, BorderLayout.SOUTH);

        wrapper.add(formCard, BorderLayout.NORTH);
        return wrapper;
    }

    public void setDomainOptions(List<String> domains) {
        courseDomainComboBox.removeAllItems();
        for (String domain : domains) {
            courseDomainComboBox.addItem(domain);
        }
    }

    public void setCourseLecturerOptions(List<User> lecturers) {
        courseLecturerComboBox.removeAllItems();
        for (User lecturer : lecturers) {
            courseLecturerComboBox.addItem(new LecturerOption(lecturer.getFullName(), lecturer.getEmail()));
        }
    }

    public String getSelectedCourseDomain() {
        Object selected = courseDomainComboBox.getSelectedItem();
        return selected == null ? "" : selected.toString();
    }

    public String getCourseName() {
        return courseNameField.getText().trim();
    }

    public String getSelectedCourseLecturerEmail() {
        LecturerOption selected = (LecturerOption) courseLecturerComboBox.getSelectedItem();
        return selected == null ? "" : selected.email();
    }

    public void clearCourseForm() {
        courseNameField.setText("");
    }

    public JButton getBackButton() {
        return backButton;
    }

    public JButton getAddCourseButton() {
        return addCourseButton;
    }

    public JComboBox<String> getCourseDomainComboBox() {
        return courseDomainComboBox;
    }

    public record LecturerOption(String name, String email) {
        @Override
        public String toString() {
            return name + " (" + email + ")";
        }
    }
}
