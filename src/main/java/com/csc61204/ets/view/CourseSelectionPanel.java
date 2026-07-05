package com.csc61204.ets.view;

import com.csc61204.ets.model.SkillDomainCatalog;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Skill domain and focus picker before browsing available courses. */
public class CourseSelectionPanel extends JPanel {

    private final JComboBox<String> skillDomainComboBox;
    private final JComboBox<String> skillFocusComboBox;
    private final JButton browseCoursesButton;
    private final JButton backButton;

    public CourseSelectionPanel(List<String> skillDomainOptions) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        skillDomainComboBox = new JComboBox<>(skillDomainOptions.toArray(new String[0]));
        skillFocusComboBox = new JComboBox<>();
        UiTheme.styleComboBox(skillDomainComboBox);
        UiTheme.styleComboBox(skillFocusComboBox);
        browseCoursesButton = UiTheme.primaryButton("Browse Courses");
        backButton = UiTheme.secondaryButton("Back to Dashboard");

        skillDomainComboBox.addActionListener(event -> refreshSkillFocusOptions());
        refreshSkillFocusOptions();

        add(UiLayout.pageHeader(
                "Course Selection",
                "Choose a skill domain and skill area, then browse all available courses."
        ), BorderLayout.NORTH);
        add(createFormCard(), BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        UiTheme.applyCardStyle(formCard);

        formCard.add(UiTheme.sectionLabel("Browse by Skill Area"));
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(UiLayout.labelledField("Skill Domain (Category)", skillDomainComboBox));
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(UiLayout.labelledField("Specific Skill", skillFocusComboBox));
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(UiTheme.mutedLabel(
                "Course difficulty is shown in the list. Select a course and enroll when you are ready."
        ));
        formCard.add(Box.createVerticalStrut(20));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.add(backButton);
        actionPanel.add(browseCoursesButton);
        formCard.add(actionPanel);

        JPanel wrapperPanel = UiLayout.pageWrapper();
        wrapperPanel.add(UiLayout.centeredForm(formCard), BorderLayout.CENTER);
        return wrapperPanel;
    }

    private void refreshSkillFocusOptions() {
        String selectedDomain = getSkillDomain();
        skillFocusComboBox.removeAllItems();
        if (selectedDomain == null) {
            return;
        }
        for (String skillFocus : SkillDomainCatalog.listSkillFocusesForDomain(selectedDomain)) {
            skillFocusComboBox.addItem(skillFocus);
        }
    }

    public String getSkillDomain() {
        return (String) skillDomainComboBox.getSelectedItem();
    }

    public String getSkillFocus() {
        return (String) skillFocusComboBox.getSelectedItem();
    }

    public JButton getBrowseCoursesButton() {
        return browseCoursesButton;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
