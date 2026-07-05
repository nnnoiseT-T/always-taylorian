package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.SkillDomainCatalog;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Learning progress chart screen. */
public class LearningProgressChartPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM-dd");

    private final List<LocalDateTime> timeline;
    private final Map<String, List<Integer>> progressByDomain;
    private final Color[] lineColors = {
            UiTheme.TAYLORS_RED,
            UiTheme.PORTAL_BLUE,
            new Color(46, 125, 50),
            new Color(123, 31, 162),
            new Color(230, 126, 34)
    };

    public LearningProgressChartPanel(List<CourseEnrollment> enrollments) {
        setPreferredSize(new Dimension(900, 230));
        setMinimumSize(new Dimension(520, 220));
        setBackground(Color.WHITE);

        List<CourseEnrollment> sortedEnrollments = (enrollments == null ? List.<CourseEnrollment>of() : enrollments).stream()
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt))
                .toList();

        timeline = sortedEnrollments.stream()
                .map(CourseEnrollment::getEnrolledAt)
                .toList();

        Map<String, Integer> completedByDomain = new HashMap<>();
        for (String domain : SkillDomainCatalog.listDomains()) {
            completedByDomain.put(domain, 0);
        }

        progressByDomain = new LinkedHashMap<>();
        for (CourseEnrollment enrollment : sortedEnrollments) {
            String domain = SkillDomainCatalog.resolveDomainForSkillFocus(enrollment.getCategory());
            if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
                completedByDomain.merge(domain, 1, Integer::sum);
            }
            int totalSlots = SkillDomainCatalog.totalCourseSlotsForDomain(domain);
            int completed = completedByDomain.getOrDefault(domain, 0);
            int progress = (int) Math.min(100, Math.round(completed * 100.0 / totalSlots));
            progressByDomain.computeIfAbsent(domain, key -> new ArrayList<>()).add(progress);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int left = 60;
        int right = width - 30;
        int top = 24;
        int bottom = height - 44;

        g2.setColor(new Color(235, 235, 235));
        for (int score = 0; score <= 100; score += 25) {
            int y = bottom - (int) ((bottom - top) * (score / 100.0));
            g2.drawLine(left, y, right, y);
            g2.setColor(UiTheme.TEXT_MUTED);
            g2.drawString(score + "%", 18, y + 4);
            g2.setColor(new Color(235, 235, 235));
        }

        g2.setColor(UiTheme.TEXT_DARK);
        g2.drawLine(left, top, left, bottom);
        g2.drawLine(left, bottom, right, bottom);

        if (timeline.isEmpty() || progressByDomain.isEmpty()) {
            g2.setFont(UiTheme.BODY_FONT);
            g2.setColor(UiTheme.TEXT_MUTED);
            g2.drawString("No learning data yet. Complete courses to see domain progress over time.", left + 20, top + 60);
            g2.dispose();
            return;
        }

        int denominator = Math.max(1, timeline.size() - 1);
        int colorIndex = 0;
        int legendY = top;
        for (Map.Entry<String, List<Integer>> entry : progressByDomain.entrySet()) {
            List<Integer> values = entry.getValue();
            if (values.isEmpty()) {
                continue;
            }

            Color color = lineColors[colorIndex % lineColors.length];
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.5f));

            List<Integer> xPoints = new ArrayList<>();
            List<Integer> yPoints = new ArrayList<>();
            for (int i = 0; i < values.size(); i++) {
                int x = left + (int) ((right - left) * (i / (double) denominator));
                int y = bottom - (int) ((bottom - top) * (values.get(i) / 100.0));
                xPoints.add(x);
                yPoints.add(y);
            }

            for (int i = 0; i < xPoints.size() - 1; i++) {
                g2.drawLine(xPoints.get(i), yPoints.get(i), xPoints.get(i + 1), yPoints.get(i + 1));
            }
            for (int i = 0; i < xPoints.size(); i++) {
                g2.fillOval(xPoints.get(i) - 4, yPoints.get(i) - 4, 8, 8);
            }

            g2.setFont(UiTheme.SMALL_FONT.deriveFont(Font.BOLD));
            g2.drawString(entry.getKey(), right - 220, legendY + colorIndex * 18);
            colorIndex++;
        }

        int labelStep = Math.max(1, timeline.size() / 4);
        g2.setFont(UiTheme.SMALL_FONT);
        g2.setColor(UiTheme.TEXT_MUTED);
        for (int i = 0; i < timeline.size(); i += labelStep) {
            int x = left + (int) ((right - left) * (i / (double) denominator));
            g2.drawString(timeline.get(i).format(DATE_FORMAT), x - 12, bottom + 18);
        }
        if ((timeline.size() - 1) % labelStep != 0) {
            int x = right;
            g2.drawString(timeline.get(timeline.size() - 1).format(DATE_FORMAT), x - 12, bottom + 18);
        }

        g2.dispose();
    }
}
