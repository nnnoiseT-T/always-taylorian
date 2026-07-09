package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;
import com.csc61204.ets.model.EnrollmentStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningPathDetailFormatterTest {

    @Test
    void buildBrowseDetails_includesSkillFocusAndCourses() {
        Course course = new Course(
                "C-01-B",
                "Clean Code",
                "Desc",
                "Computing",
                "Software Construction",
                CourseLevel.BEGINNER,
                "OOP",
                "Outcome"
        );
        List<CourseEnrollment> history = List.of(completed("Software Construction"));

        String details = LearningPathDetailFormatter.buildBrowseDetails(
                "Computing",
                "Software Construction",
                CourseLevel.INTERMEDIATE,
                List.of(course),
                history
        );

        assertAll(
                () -> assertTrue(details.contains("Software Construction")),
                () -> assertTrue(details.contains("Clean Code")),
                () -> assertTrue(details.contains("Intermediate"))
        );
    }

    @Test
    void buildPersonalizedDetails_includesStrategyAndReasons() {
        Course course = new Course(
                "C-02-B",
                "Web Basics",
                "Desc",
                "Computing",
                "Web Development Technologies",
                CourseLevel.BEGINNER,
                "HTML",
                "Outcome"
        );
        CourseRecommendation recommendation = new CourseRecommendation(course, "Continue your web journey.");

        String details = LearningPathDetailFormatter.buildPersonalizedDetails(
                "Next Step",
                List.of(recommendation),
                2
        );

        assertAll(
                () -> assertTrue(details.contains("Next Step")),
                () -> assertTrue(details.contains("Web Basics")),
                () -> assertTrue(details.contains("Continue your web journey"))
        );
    }

    @Test
    void buildCompletionDetails_listsCompletedCoursesAndMilestone() {
        CourseEnrollment latest = new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Clean Code",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        );
        List<CourseEnrollment> history = List.of(completed("Web Development Technologies", "Web Basics"));

        String details = LearningPathDetailFormatter.buildCompletionDetails(
                latest,
                history,
                "Bronze medal unlocked!"
        );

        assertAll(
                () -> assertTrue(details.contains("Bronze medal unlocked")),
                () -> assertTrue(details.contains("Clean Code")),
                () -> assertTrue(details.contains("Web Basics"))
        );
    }

    private CourseEnrollment completed(String skillFocus) {
        return completed(skillFocus, "Course");
    }

    private CourseEnrollment completed(String skillFocus, String title) {
        return new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                title,
                skillFocus,
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "msg",
                "details",
                LocalDateTime.now()
        );
    }
}
