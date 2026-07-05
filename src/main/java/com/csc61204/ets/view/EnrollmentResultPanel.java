package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.MedalTier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** Confirmation view shown after successful course registration. */
public class EnrollmentResultPanel extends JPanel {

    private final JButton dashboardButton;
    private final JButton profileButton;
    private final JButton historyButton;

    public EnrollmentResultPanel(CourseEnrollment enrollment) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        dashboardButton = UiTheme.primaryButton("Return to Dashboard");
        profileButton = UiTheme.secondaryButton("View Alumni Profile");
        historyButton = UiTheme.secondaryButton("View My Courses");

        MedalTier tier = MedalTier.fromCourseLevel(enrollment.getLevel());
        add(UiLayout.pageHeader(
                "Medal Unlocked",
                tier.getIcon() + " " + tier.getLabel() + " earned in " + enrollment.getCategory()
        ), BorderLayout.NORTH);
        add(createResultCard(enrollment), BorderLayout.CENTER);
    }

    private JPanel createResultCard(CourseEnrollment enrollment) {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setOpaque(false);
        wrapperPanel.setBorder(BorderFactory.createEmptyBorder(42, 140, 42, 140));

        JPanel card = new JPanel(new GridLayout(7, 1, 10, 10));
        UiTheme.applyCardStyle(card);

        MedalTier tier = MedalTier.fromCourseLevel(enrollment.getLevel());
        JLabel medalLabel = new JLabel(tier.getIcon() + "  " + enrollment.getCategory() + " " + tier.getLabel());
        medalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        medalLabel.setForeground(UiTheme.TAYLORS_RED);

        card.add(UiTheme.sectionLabel("Course Completion Summary"));
        card.add(medalLabel);
        card.add(new JLabel("Course: " + enrollment.getCourseTitle()));
        card.add(new JLabel("Skill Domain: " + enrollment.getCategory()));
        card.add(new JLabel("Level: " + enrollment.getLevel()));
        card.add(new JLabel("Milestone: " + enrollment.getMilestoneMessage()));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(historyButton);
        actionPanel.add(profileButton);
        actionPanel.add(dashboardButton);
        card.add(actionPanel);

        wrapperPanel.add(card, BorderLayout.NORTH);
        return wrapperPanel;
    }

    public JButton getDashboardButton() {
        return dashboardButton;
    }

    public JButton getProfileButton() {
        return profileButton;
    }

    public JButton getHistoryButton() {
        return historyButton;
    }
}
