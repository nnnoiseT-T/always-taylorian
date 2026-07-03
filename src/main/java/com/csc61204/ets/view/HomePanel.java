package com.csc61204.ets.view;

import com.csc61204.ets.AppBranding;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;

import javax.swing.JButton;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Alumni home dashboard with shortcuts and recent enrollments. */
public class HomePanel extends JPanel {

    private final List<CourseEnrollment> enrollments;
    private final Map<String, Integer> totalCoursesByCategory;
    private final Consumer<CourseEnrollment> detailAction;
    private JButton courseSelectionButton;
    private JButton learningPathButton;
    private JButton myCoursesButton;
    private JButton skillProfileButton;
    private JButton logoutButton;

    public HomePanel(
            List<CourseEnrollment> enrollments,
            Map<String, Integer> totalCoursesByCategory,
            Consumer<CourseEnrollment> detailAction
    ) {
        this.enrollments = enrollments == null ? List.of() : List.copyOf(enrollments);
        this.totalCoursesByCategory = totalCoursesByCategory == null ? Map.of() : Map.copyOf(totalCoursesByCategory);
        this.detailAction = detailAction;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        logoutButton = UiLayout.compactActionButton("Logout");
        add(UiLayout.heroHeader(
                "Welcome to " + AppBranding.APP_NAME,
                AppBranding.TAGLINE,
                AppBranding.MODULE_LABEL,
                logoutButton
        ), BorderLayout.NORTH);
        add(createDashboardPanel(), BorderLayout.CENTER);
    }

    private JPanel createDashboardPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout(16, 16));
        wrapperPanel.setBackground(UiTheme.BACKGROUND);
        wrapperPanel.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JPanel shortcutPanel = new JPanel(new GridLayout(2, 2, 18, 18));
        shortcutPanel.setOpaque(false);
        shortcutPanel.setPreferredSize(new Dimension(0, 320));

        DashboardCard courseSelectionCard = new DashboardCard(
                "Course Selection",
                "Browse courses by skill domain and enroll in the level you want.",
                "Browse"
        );
        DashboardCard learningPathCard = new DashboardCard(
                "Learning Path",
                "Get personalised next-step recommendations based on your learning history.",
                "Start"
        );
        DashboardCard myCoursesCard = new DashboardCard(
                "My Courses",
                "Manage enrollments, open course resources, and review completed courses.",
                "Open"
        );
        DashboardCard skillProfileCard = new DashboardCard(
                "Alumni Profile",
                "View your medals: Bronze for Beginner, Silver for Intermediate, Gold for Advanced.",
                "View"
        );
        courseSelectionButton = courseSelectionCard.getActionButton();
        learningPathButton = learningPathCard.getActionButton();
        myCoursesButton = myCoursesCard.getActionButton();
        skillProfileButton = skillProfileCard.getActionButton();

        shortcutPanel.add(courseSelectionCard);
        shortcutPanel.add(learningPathCard);
        shortcutPanel.add(myCoursesCard);
        shortcutPanel.add(skillProfileCard);

        JPanel analyticsPanel = new JPanel(new GridLayout(1, 2, 24, 24));
        analyticsPanel.setOpaque(false);
        analyticsPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
        analyticsPanel.add(createLearningProgressWidget());
        analyticsPanel.add(createRecentEnrollmentsWidget());

        wrapperPanel.add(shortcutPanel, BorderLayout.NORTH);
        wrapperPanel.add(analyticsPanel, BorderLayout.CENTER);
        return wrapperPanel;
    }

    private JPanel createLearningProgressWidget() {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        UiTheme.applyCardStyle(card);

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(UiTheme.sectionLabel("Learning Progress"), BorderLayout.WEST);
        card.add(header, BorderLayout.NORTH);

        long completedCount = enrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        long registeredCount = enrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.REGISTERED)
                .count();

        JPanel stats = new JPanel(new GridLayout(3, 2, 8, 6));
        stats.setOpaque(false);
        stats.add(UiTheme.mutedLabel("Completed Courses"));
        stats.add(UiTheme.valueLabel(String.valueOf(completedCount)));
        stats.add(UiTheme.mutedLabel("Active Enrollments"));
        stats.add(UiTheme.valueLabel(String.valueOf(registeredCount)));
        stats.add(UiTheme.mutedLabel("Total Records"));
        stats.add(UiTheme.valueLabel(String.valueOf(enrollments.size())));

        JPanel bars = new JPanel(new GridLayout(3, 1, 4, 6));
        bars.setOpaque(false);
        List<Map.Entry<String, Long>> categoryCounts = enrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .collect(Collectors.groupingBy(CourseEnrollment::getCategory, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .toList();
        if (categoryCounts.isEmpty()) {
            bars.add(createCategoryBar("No completed courses yet", 0));
            bars.add(createCategoryBar("Browse courses or open Learning Path", 0));
            bars.add(createCategoryBar("Milestones will appear here", 0));
        } else {
            categoryCounts.forEach(entry -> {
                int totalCourses = totalCoursesByCategory.getOrDefault(entry.getKey(), 0);
                int progress = calculateCategoryProgress(entry.getValue().intValue(), totalCourses);
                bars.add(createCategoryBar(entry.getKey(), progress));
            });
            for (int i = categoryCounts.size(); i < 3; i++) {
                bars.add(createCategoryBar("-", 0));
            }
        }

        card.add(stats, BorderLayout.CENTER);
        card.add(bars, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createRecentEnrollmentsWidget() {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        UiTheme.applyCardStyle(card);
        card.add(UiTheme.sectionLabel("Recent Enrollments"), BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setOpaque(false);

        List<CourseEnrollment> recentEnrollments = enrollments.stream()
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt).reversed())
                .toList();

        if (recentEnrollments.isEmpty()) {
            rows.add(EnrollmentRows.emptyCard("No enrollments yet. Browse courses or open Learning Path to get started."));
        } else {
            for (int i = 0; i < recentEnrollments.size(); i++) {
                rows.add(EnrollmentRows.compactClickable(recentEnrollments.get(i), detailAction));
                if (i < recentEnrollments.size() - 1) {
                    rows.add(Box.createVerticalStrut(10));
                }
            }
        }

        JScrollPane scrollPane = new JScrollPane(rows);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setPreferredSize(new Dimension(0, 220));
        scrollPane.setMinimumSize(new Dimension(0, 180));

        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private int calculateCategoryProgress(int completedCourses, int totalCourses) {
        if (totalCourses <= 0 || completedCourses <= 0) {
            return 0;
        }
        return (int) Math.min(100, Math.round((double) completedCourses / totalCourses * 100));
    }

    private JPanel createCategoryBar(String labelText, int value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.min(value, 100));
        bar.setStringPainted(true);
        bar.setString(Math.min(value, 100) + "%");
        bar.setForeground(UiTheme.TAYLORS_RED);
        bar.setBackground(new Color(238, 238, 238));

        row.add(label, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    public JButton getCourseSelectionButton() {
        return courseSelectionButton;
    }

    public JButton getLearningPathButton() {
        return learningPathButton;
    }

    public JButton getMyCoursesButton() {
        return myCoursesButton;
    }

    public JButton getSkillProfileButton() {
        return skillProfileButton;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }
}
