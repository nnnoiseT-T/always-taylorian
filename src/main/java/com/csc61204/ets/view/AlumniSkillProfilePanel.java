package com.csc61204.ets.view;

import com.csc61204.ets.model.AlumniProfileSummary;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.MilestoneMedal;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Function;

/** Alumni profile with medals, progress chart, and AI learning advice. */
public class AlumniSkillProfilePanel extends JPanel {

    private final JButton backButton;
    private final JPanel milestonePanel;
    private final JLabel nameValueLabel;
    private final JLabel emailValueLabel;
    private final JLabel alumniIdValueLabel;
    private final JLabel completedValueLabel;
    private final JLabel activeValueLabel;

    public AlumniSkillProfilePanel(
            AlumniProfileSummary profileSummary,
            List<CourseEnrollment> enrollments,
            Function<String, String> ragAdviceGenerator
    ) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        backButton = UiTheme.secondaryButton("Back to Dashboard");
        milestonePanel = new JPanel();
        nameValueLabel = UiTheme.valueLabel("-");
        emailValueLabel = UiTheme.valueLabel("-");
        alumniIdValueLabel = UiTheme.valueLabel("-");
        completedValueLabel = UiTheme.valueLabel("-");
        activeValueLabel = UiTheme.valueLabel("-");

        add(UiLayout.pageHeader(
                "Alumni Profile",
                "Bronze, Silver, and Gold medals unlock as you complete courses.",
                backButton
        ), BorderLayout.NORTH);
        add(createMainPanel(enrollments, ragAdviceGenerator), BorderLayout.CENTER);
        setProfileSummary(profileSummary);
    }

    private JPanel createMainPanel(List<CourseEnrollment> enrollments, Function<String, String> ragAdviceGenerator) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        wrapper.add(createPersonalInfoCard());
        wrapper.add(createSectionSpacer());
        wrapper.add(createMilestoneCard());
        wrapper.add(createSectionSpacer());
        wrapper.add(createProgressCard(enrollments));
        wrapper.add(createSectionSpacer());
        wrapper.add(createRagCard(enrollments, ragAdviceGenerator));

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(scrollPane, BorderLayout.CENTER);
        return container;
    }

    private JPanel createProgressCard(List<CourseEnrollment> enrollments) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        UiTheme.applyCardStyle(card);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));
        card.add(UiTheme.sectionLabel("Long-Term Learning Progress by Skill Domain"), BorderLayout.NORTH);
        card.add(new LearningProgressChartPanel(enrollments), BorderLayout.CENTER);
        return card;
    }

    private JPanel createRagCard(List<CourseEnrollment> enrollments, Function<String, String> ragAdviceGenerator) {
        JPanel card = new JPanel(new BorderLayout());
        UiTheme.applyCardStyle(card);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 480));
        card.add(new RagAdvicePanel(enrollments, ragAdviceGenerator), BorderLayout.CENTER);
        return card;
    }

    private JPanel createPersonalInfoCard() {
        JPanel card = new JPanel(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(card);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        card.add(UiTheme.sectionLabel("Personal Information"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 12, 10));
        grid.setOpaque(false);
        grid.add(UiTheme.mutedLabel("Full Name"));
        grid.add(nameValueLabel);
        grid.add(UiTheme.mutedLabel("Email"));
        grid.add(emailValueLabel);
        grid.add(UiTheme.mutedLabel("Alumni ID"));
        grid.add(alumniIdValueLabel);

        JPanel stats = new JPanel(new GridLayout(2, 2, 12, 8));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        stats.add(UiTheme.mutedLabel("Completed Courses"));
        stats.add(completedValueLabel);
        stats.add(UiTheme.mutedLabel("Active Enrollments"));
        stats.add(activeValueLabel);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(grid, BorderLayout.NORTH);
        content.add(stats, BorderLayout.CENTER);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMilestoneCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        UiTheme.applyCardStyle(card);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(UiTheme.sectionLabel("Milestone Medals"), BorderLayout.NORTH);
        card.add(UiTheme.mutedLabel("Only earned medals are shown here."), BorderLayout.SOUTH);

        milestonePanel.setLayout(new GridLayout(0, 3, 12, 12));
        milestonePanel.setOpaque(false);
        card.add(milestonePanel, BorderLayout.CENTER);
        return card;
    }

    public void setProfileSummary(AlumniProfileSummary profileSummary) {
        nameValueLabel.setText(profileSummary.getAlumni().getFullName());
        emailValueLabel.setText(profileSummary.getAlumni().getEmail());
        alumniIdValueLabel.setText(profileSummary.getAlumni().getIdentifier());
        completedValueLabel.setText(String.valueOf(profileSummary.getCompletedCourses()));
        activeValueLabel.setText(String.valueOf(profileSummary.getActiveEnrollments()));

        milestonePanel.removeAll();
        if (profileSummary.getMilestoneMedals().isEmpty()) {
            milestonePanel.setLayout(new BorderLayout());
            milestonePanel.add(createEmptyStateLabel(
                    "No medals yet. Complete a Beginner, Intermediate, or Advanced course to earn Bronze, Silver, or Gold."
            ), BorderLayout.CENTER);
        } else {
            milestonePanel.setLayout(new GridLayout(0, 3, 12, 12));
            for (MilestoneMedal medal : profileSummary.getMilestoneMedals()) {
                milestonePanel.add(createMedalTile(medal));
            }
        }

        revalidate();
        repaint();
    }

    private JPanel createMedalTile(MilestoneMedal medal) {
        JPanel tile = new JPanel(new BorderLayout(4, 4));
        tile.setOpaque(true);
        tile.setBackground(medalBackground(medal));
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(medalBorder(medal)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel iconLabel = new JLabel(medal.getTier().getIcon());
        iconLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 28));

        JLabel titleLabel = new JLabel(medal.getTitle());
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        titleLabel.setForeground(UiTheme.TEXT_DARK);

        JLabel descriptionLabel = new JLabel("<html><div style='width:180px;line-height:1.35;'>"
                + medal.getDescription()
                + "</div></html>");
        descriptionLabel.setFont(UiTheme.SMALL_FONT);
        descriptionLabel.setForeground(UiTheme.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(descriptionLabel);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(textPanel, BorderLayout.CENTER);
        tile.add(top, BorderLayout.CENTER);
        return tile;
    }

    private Color medalBackground(MilestoneMedal medal) {
        return switch (medal.getTier()) {
            case BRONZE -> new Color(255, 244, 232);
            case SILVER -> new Color(245, 247, 250);
            case GOLD -> new Color(255, 248, 220);
        };
    }

    private Color medalBorder(MilestoneMedal medal) {
        return switch (medal.getTier()) {
            case BRONZE -> new Color(205, 127, 50);
            case SILVER -> new Color(160, 170, 180);
            case GOLD -> new Color(212, 175, 55);
        };
    }

    private JLabel createEmptyStateLabel(String message) {
        JLabel label = new JLabel(message);
        label.setFont(UiTheme.BODY_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        return label;
    }

    private JPanel createSectionSpacer() {
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(10, 16));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        return spacer;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
