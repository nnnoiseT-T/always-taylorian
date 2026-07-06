package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/** Lecturer student data screen. */
public class LecturerStudentDataPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final JButton backButton;
    private final JLabel beginnerStatsLabel;
    private final JLabel intermediateStatsLabel;
    private final JLabel advancedStatsLabel;
    private final JLabel summaryLabel;
    private final DefaultTableModel tableModel;

    public LecturerStudentDataPanel(String category) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        backButton = UiTheme.secondaryButton("Back to Lecturer Dashboard");
        beginnerStatsLabel = createMetricLabel("Beginner: -");
        intermediateStatsLabel = createMetricLabel("Intermediate: -");
        advancedStatsLabel = createMetricLabel("Advanced: -");
        summaryLabel = UiTheme.mutedLabel("Student enrollment records for " + category + ".");

        tableModel = new DefaultTableModel(
                new String[]{"Alumni Email", "Course", "Level", "Status", "Enrolled"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        add(UiLayout.pageHeader(
                "Student Data",
                "Review alumni enrollments and completion progress for " + category + ".",
                backButton
        ), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(16, 16));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        JPanel statsCard = new JPanel(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(statsCard);
        statsCard.add(UiTheme.sectionLabel("Enrollment Overview"), BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(beginnerStatsLabel);
        stats.add(intermediateStatsLabel);
        stats.add(advancedStatsLabel);
        statsCard.add(stats, BorderLayout.CENTER);
        statsCard.add(summaryLabel, BorderLayout.SOUTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(UiTheme.BODY_FONT);
        table.getTableHeader().setFont(UiTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD));

        JPanel tableCard = new JPanel(new BorderLayout(8, 8));
        UiTheme.applyCardStyle(tableCard);
        tableCard.add(UiTheme.sectionLabel("Enrollment Records"), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 360));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(statsCard, BorderLayout.NORTH);
        wrapper.add(tableCard, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel createMetricLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD));
        label.setForeground(UiTheme.TAYLORS_RED);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.SOFT_GREY),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return label;
    }

    public void setEnrollmentData(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> safeEnrollments = enrollments == null ? List.of() : enrollments.stream()
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt).reversed())
                .toList();

        tableModel.setRowCount(0);
        for (CourseEnrollment enrollment : safeEnrollments) {
            tableModel.addRow(new Object[]{
                    enrollment.getAlumniEmail(),
                    enrollment.getCourseTitle(),
                    enrollment.getLevel(),
                    enrollment.getStatus(),
                    enrollment.getEnrolledAt().format(DATE_FORMAT)
            });
        }

        long participants = safeEnrollments.stream().map(CourseEnrollment::getAlumniEmail).distinct().count();
        long completed = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        long active = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.REGISTERED)
                .count();

        beginnerStatsLabel.setText(formatLevelStats(CourseLevel.BEGINNER, safeEnrollments));
        intermediateStatsLabel.setText(formatLevelStats(CourseLevel.INTERMEDIATE, safeEnrollments));
        advancedStatsLabel.setText(formatLevelStats(CourseLevel.ADVANCED, safeEnrollments));
        summaryLabel.setText(
                "Participating alumni: " + participants
                        + "  |  Active: " + active
                        + "  |  Completed: " + completed
                        + "  |  Total records: " + safeEnrollments.size()
        );
    }

    private String formatLevelStats(CourseLevel level, List<CourseEnrollment> enrollments) {
        long total = enrollments.stream().filter(enrollment -> enrollment.getLevel() == level).count();
        long completed = enrollments.stream()
                .filter(enrollment -> enrollment.getLevel() == level)
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        return level.displayName() + ": " + completed + "/" + total + " completed";
    }

    public JButton getBackButton() {
        return backButton;
    }
}
