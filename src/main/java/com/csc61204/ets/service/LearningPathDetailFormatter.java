package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;
import com.csc61204.ets.model.EnrollmentStatus;

import java.util.List;
import java.util.stream.Collectors;

/** Formats human-readable learning path summaries for the UI. */
final class LearningPathDetailFormatter {

    private LearningPathDetailFormatter() {
    }

    static String buildBrowseDetails(
            String skillDomain,
            String skillFocus,
            CourseLevel selectableLevel,
            List<Course> courses,
            List<CourseEnrollment> enrollmentHistory
    ) {
        long completedCount = enrollmentHistory.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .filter(enrollment -> enrollment.getCategory().equalsIgnoreCase(skillFocus))
                .count();

        StringBuilder builder = new StringBuilder("Skill domain: ").append(skillDomain);
        builder.append("\nSpecific skill: ").append(skillFocus);
        builder.append("\n- Completed courses in this skill: ").append(completedCount);
        builder.append("\n- Next selectable level: ").append(selectableLevel.displayName());
        builder.append("\n\nAvailable courses:");
        for (Course course : courses) {
            builder.append("\n- ")
                    .append(course.getTitle())
                    .append(" (")
                    .append(course.getLevel())
                    .append(")");
            builder.append("\n  Skills: ").append(course.getSkillsTaught());
        }
        return builder.toString();
    }

    static String buildPersonalizedDetails(
            String strategyLabel,
            List<CourseRecommendation> recommendations,
            long completedCount
    ) {
        StringBuilder builder = new StringBuilder("Strategy: ").append(strategyLabel);
        builder.append("\n- Completed courses so far: ").append(completedCount);
        builder.append("\n\nRecommended next steps:");
        for (CourseRecommendation recommendation : recommendations) {
            Course course = recommendation.getCourse();
            builder.append("\n- ")
                    .append(course.getTitle())
                    .append(" (")
                    .append(course.getLevel())
                    .append(", ")
                    .append(course.getSkillFocus())
                    .append(")");
            builder.append("\n  Why: ").append(recommendation.getReason());
        }
        return builder.toString();
    }

    static String buildCompletionDetails(
            CourseEnrollment enrollment,
            List<CourseEnrollment> enrollmentHistory,
            String milestoneMessage
    ) {
        List<String> completedCourses = enrollmentHistory.stream()
                .filter(record -> record.getStatus() == EnrollmentStatus.COMPLETED)
                .map(CourseEnrollment::getCourseTitle)
                .collect(Collectors.toList());
        if (!completedCourses.contains(enrollment.getCourseTitle())) {
            completedCourses.add(enrollment.getCourseTitle());
        }

        StringBuilder builder = new StringBuilder("Learning milestone summary:");
        builder.append("\n- ").append(milestoneMessage);
        builder.append("\n- Latest course: ").append(enrollment.getCourseTitle());
        builder.append("\n- Level: ").append(enrollment.getLevel());
        builder.append("\n- Skill domain: ").append(enrollment.getCategory());
        builder.append("\n\nCompleted courses in your profile:");
        for (String title : completedCourses) {
            builder.append("\n- ").append(title);
        }
        builder.append("\n\nOpen Alumni Profile to view your Bronze, Silver, and Gold medals.");
        return builder.toString();
    }
}
