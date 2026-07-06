package com.csc61204.ets.view;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.GridLayout;
import java.util.Optional;

/** Lecturer course materials screen. */
public class LecturerCourseMaterialsPanel extends LecturerLevelEditorShell {

    private final JLabel courseTitleLabel;
    private final JTextArea materialsArea;

    public LecturerCourseMaterialsPanel(String category) {
        super(
                category,
                "Course Learning Materials",
                "Edit study notes and resources for each level in ",
                "Save Materials"
        );
        courseTitleLabel = UiTheme.mutedLabel("Select a level to view the linked catalog course.");
        materialsArea = new JTextArea(16, 40);
        materialsArea.setLineWrap(true);
        materialsArea.setWrapStyleWord(true);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 8));
        top.setOpaque(false);
        top.add(UiLayout.labelledField("Course Level", levelComboBox));
        top.add(courseTitleLabel);
        mountEditor(top, "Learning Materials", materialsArea, 360);
    }

    public void setSelectedLevel(CourseLevel level) {
        levelComboBox.setSelectedItem(level);
    }

    public void setLinkedCourse(Optional<Course> course) {
        if (course.isEmpty()) {
            courseTitleLabel.setText("No catalog course is linked to this level.");
            return;
        }
        Course linked = course.get();
        courseTitleLabel.setText("Linked course: " + linked.getTitle() + " (" + linked.getId() + ")");
    }

    public void setMaterialsText(String materials) {
        materialsArea.setText(materials == null ? "" : materials);
    }

    public String getMaterialsText() {
        return materialsArea.getText().trim();
    }
}
