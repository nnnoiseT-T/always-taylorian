package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Alumni enrollment stats and progress list for lecturer dashboards. */
public final class AlumniPerformanceListPanel extends JPanel {

    private final JLabel totalEnrollmentsLabel;
    private final JLabel participatingAlumniLabel;
    private final JLabel completedCoursesLabel;
    private final DefaultListModel<AlumniPerformanceItem> listModel;

    public AlumniPerformanceListPanel() {
        super(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(this);

        totalEnrollmentsLabel = UiTheme.metricLabel("Total enrollments: -");
        participatingAlumniLabel = UiTheme.metricLabel("Participating alumni: -");
        completedCoursesLabel = UiTheme.metricLabel("Completed courses: -");

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(totalEnrollmentsLabel);
        stats.add(participatingAlumniLabel);
        stats.add(completedCoursesLabel);

        listModel = new DefaultListModel<>();
        JList<AlumniPerformanceItem> performanceList = new JList<>(listModel);
        performanceList.setCellRenderer(new AlumniPerformanceRenderer());
        performanceList.setFont(UiTheme.BODY_FONT);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UiTheme.sectionLabel("Alumni Participation and Progress"), BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(performanceList), BorderLayout.CENTER);
    }

    public void setEnrollments(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> safeEnrollments = enrollments == null ? List.of() : enrollments;
        int totalEnrollments = safeEnrollments.size();
        long participantCount = safeEnrollments.stream()
                .map(CourseEnrollment::getAlumniEmail)
                .distinct()
                .count();
        long completedCount = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();

        totalEnrollmentsLabel.setText("Total enrollments: " + totalEnrollments);
        participatingAlumniLabel.setText("Participating alumni: " + participantCount);
        completedCoursesLabel.setText(
                totalEnrollments == 0 ? "Completed courses: -" : "Completed courses: " + completedCount
        );

        listModel.clear();
        if (safeEnrollments.isEmpty()) {
            listModel.addElement(AlumniPerformanceItem.empty("No alumni enrollments yet for this skill domain."));
            return;
        }

        Map<String, List<CourseEnrollment>> enrollmentsByAlumni = safeEnrollments.stream()
                .collect(Collectors.groupingBy(
                        CourseEnrollment::getAlumniEmail,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        enrollmentsByAlumni.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().toLowerCase()))
                .forEach(entry -> {
                    List<CourseEnrollment> alumniEnrollments = entry.getValue();
                    long completed = alumniEnrollments.stream()
                            .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                            .count();
                    listModel.addElement(new AlumniPerformanceItem(
                            entry.getKey(),
                            alumniEnrollments.size(),
                            (int) completed
                    ));
                });
    }

    private static final class AlumniPerformanceItem {
        private final String alumniEmail;
        private final int enrollments;
        private final int completedCourses;
        private final boolean empty;

        private AlumniPerformanceItem(String alumniEmail, int enrollments, int completedCourses) {
            this.alumniEmail = alumniEmail;
            this.enrollments = enrollments;
            this.completedCourses = completedCourses;
            this.empty = false;
        }

        private AlumniPerformanceItem(String message) {
            this.alumniEmail = message;
            this.enrollments = 0;
            this.completedCourses = 0;
            this.empty = true;
        }

        private static AlumniPerformanceItem empty(String message) {
            return new AlumniPerformanceItem(message);
        }
    }

    private static final class AlumniPerformanceRenderer extends JPanel implements ListCellRenderer<AlumniPerformanceItem> {
        private final JLabel titleLabel;
        private final JLabel detailLabel;
        private final JProgressBar progressBar;

        private AlumniPerformanceRenderer() {
            setLayout(new BorderLayout(10, 6));
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

            titleLabel = new JLabel();
            titleLabel.setFont(UiTheme.BODY_FONT.deriveFont(java.awt.Font.BOLD));
            titleLabel.setForeground(UiTheme.TEXT_DARK);

            detailLabel = new JLabel();
            detailLabel.setFont(UiTheme.SMALL_FONT);
            detailLabel.setForeground(UiTheme.TEXT_MUTED);

            progressBar = new JProgressBar(0, 100);
            progressBar.setPreferredSize(new Dimension(140, 14));
            progressBar.setStringPainted(true);
            progressBar.setForeground(UiTheme.TAYLORS_RED);
            progressBar.setBackground(UiTheme.SOFT_GREY);

            JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
            textPanel.setOpaque(false);
            textPanel.add(titleLabel);
            textPanel.add(detailLabel);

            add(textPanel, BorderLayout.CENTER);
            add(progressBar, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends AlumniPerformanceItem> list,
                AlumniPerformanceItem item,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            setBackground(isSelected ? new Color(245, 229, 232) : Color.WHITE);
            if (item.empty) {
                titleLabel.setText(item.alumniEmail);
                detailLabel.setText("Alumni appear here after enrolling in this skill domain.");
                progressBar.setValue(0);
                progressBar.setString("0%");
            } else {
                int progress = item.enrollments == 0
                        ? 0
                        : (int) Math.round((double) item.completedCourses / item.enrollments * 100);
                titleLabel.setText(item.alumniEmail);
                detailLabel.setText("Enrollments: " + item.enrollments + " | Completed: " + item.completedCourses);
                progressBar.setValue(progress);
                progressBar.setString(progress + "%");
            }
            return this;
        }
    }
}
