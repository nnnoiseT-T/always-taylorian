package com.csc61204.ets.model;

/** Course recommendation. */
public class CourseRecommendation {

    private final Course course;
    private final String reason;

    public CourseRecommendation(Course course, String reason) {
        this.course = course;
        this.reason = reason == null || reason.isBlank()
                ? "Recommended based on your learning history."
                : reason;
    }

    public Course getCourse() {
        return course;
    }

    public String getReason() {
        return reason;
    }
}
