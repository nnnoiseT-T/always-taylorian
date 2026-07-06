package com.csc61204.ets.view;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Optional;

/** Lecturer course catalog screen. */
public class LecturerCourseCatalogPanel extends LecturerLevelEditorShell {

    private final JTextField courseNumberField;
    private final JTextField courseTitleField;
    private final JTextField lecturerNameField;
    private final JTextArea descriptionArea;

    public LecturerCourseCatalogPanel(String category) {
        super(
                category,
                "Course Descriptions",
                "Review course details and edit the alumni-facing description for ",
                "Save Description"
        );
        courseNumberField = readOnlyField();
        courseTitleField = readOnlyField();
        lecturerNameField = readOnlyField();
        descriptionArea = new JTextArea(10, 40);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 8));
        top.setOpaque(false);
        top.add(UiLayout.labelledField("Course Level", levelComboBox));
        top.add(UiLayout.labelledField("Course Number", courseNumberField));
        top.add(UiLayout.labelledField("Course Name", courseTitleField));
        top.add(UiLayout.labelledField("Lecturer", lecturerNameField));
        mountEditor(top, "Course Description", descriptionArea, 220);
    }

    public void setLinkedCourse(Optional<Course> course, String lecturerName) {
        if (course.isEmpty()) {
            courseNumberField.setText("");
            courseTitleField.setText("No catalog course is linked to this level.");
            lecturerNameField.setText(lecturerName == null ? "" : lecturerName);
            return;
        }
        Course linked = course.get();
        courseNumberField.setText(linked.getId());
        courseTitleField.setText(linked.getTitle());
        lecturerNameField.setText(lecturerName == null ? "" : lecturerName);
    }

    public void setDescriptionText(String description) {
        descriptionArea.setText(description == null ? "" : description);
    }

    public String getDescriptionText() {
        return descriptionArea.getText().trim();
    }

    private static JTextField readOnlyField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setFocusable(false);
        field.setBackground(new Color(245, 245, 245));
        field.setPreferredSize(new Dimension(0, 34));
        return field;
    }
}
