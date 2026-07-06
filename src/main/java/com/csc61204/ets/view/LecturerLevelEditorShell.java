package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseLevel;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Shared shell for per-level lecturer editor screens. */
abstract class LecturerLevelEditorShell extends JPanel {

    protected final JButton backButton;
    protected final JButton saveButton;
    protected final JComboBox<CourseLevel> levelComboBox;

    protected LecturerLevelEditorShell(String category, String title, String subtitlePrefix, String saveLabel) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        backButton = UiTheme.secondaryButton("Back to Lecturer Dashboard");
        saveButton = UiTheme.primaryButton(saveLabel);
        levelComboBox = new JComboBox<>(CourseLevel.values());
        UiTheme.styleComboBox(levelComboBox);

        add(UiLayout.pageHeader(title, subtitlePrefix + category + ".", backButton), BorderLayout.NORTH);
    }

    protected void mountEditor(JPanel topSection, String editorLabel, JTextArea editor, int editorHeight) {
        editor.setFont(UiTheme.BODY_FONT);

        JPanel editorPanel = new JPanel(new BorderLayout(8, 8));
        editorPanel.setOpaque(false);
        editorPanel.add(UiTheme.sectionLabel(editorLabel), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(editor);
        scrollPane.setPreferredSize(new Dimension(0, editorHeight));
        editorPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(saveButton);

        add(UiLayout.editorCard(topSection, editorPanel, actions), BorderLayout.CENTER);
    }

    public CourseLevel getSelectedLevel() {
        return (CourseLevel) levelComboBox.getSelectedItem();
    }

    public JButton getBackButton() {
        return backButton;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JComboBox<CourseLevel> getLevelComboBox() {
        return levelComboBox;
    }
}
