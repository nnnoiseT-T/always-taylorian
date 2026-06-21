package com.csc61204.ets.model;

import java.time.LocalDateTime;

/** Course enrollment. */
public class CourseEnrollment {

    private final long id;
    private final String alumniEmail;
    private final String courseId;
    private final String courseTitle;
    private final String category;
    private final CourseLevel level;
    private final EnrollmentStatus status;
    private final String milestoneMessage;
    private final String recommendationDetails;
    private final LocalDateTime enrolledAt;

    public CourseEnrollment(
            String alumniEmail,
            String courseId,
            String courseTitle,
            String category,
            CourseLevel level,
            EnrollmentStatus status,
            String milestoneMessage,
            String recommendationDetails,
            LocalDateTime enrolledAt
    ) {
        this(0L, alumniEmail, courseId, courseTitle, category, level, status, milestoneMessage, recommendationDetails, enrolledAt);
    }

    public CourseEnrollment(
            long id,
            String alumniEmail,
            String courseId,
            String courseTitle,
            String category,
            CourseLevel level,
            EnrollmentStatus status,
            String milestoneMessage,
            String recommendationDetails,
            LocalDateTime enrolledAt
    ) {
        this.id = id;
        this.alumniEmail = alumniEmail;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.category = category;
        this.level = level;
        this.status = status;
        this.milestoneMessage = milestoneMessage;
        this.recommendationDetails = recommendationDetails;
        this.enrolledAt = enrolledAt;
    }

    public long getId() {
        return id;
    }

    public String getAlumniEmail() {
        return alumniEmail;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCategory() {
        return category;
    }

    public CourseLevel getLevel() {
        return level;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public String getMilestoneMessage() {
        return milestoneMessage;
    }

    public String getRecommendationDetails() {
        return recommendationDetails;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }
}
