package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.LearningPathResult;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningPathServiceValidationTest extends DatabaseTestSupport {

    private LearningPathService learningPathService;

    @BeforeEach
    void setUp() {
        learningPathService = new LearningPathService(
                new CourseRepository(),
                new CourseEnrollmentRepository(),
                new AlumniMilestoneService(),
                new MilestoneNotifier()
        );
    }

    @Test
    void browseCourses_withInvalidDomain_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.browseCourses("Unknown Domain", "Software Construction", List.of())
        );
    }

    @Test
    void browseCourses_withInvalidSkillFocus_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.browseCourses("Computing", "Unknown Focus", List.of())
        );
    }

    @Test
    void registerForCourse_withoutEmail_throws() {
        Course course = learningPathService.findCourseById("C-01-B").orElseThrow();

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.registerForCourse("  ", course)
        );
    }

    @Test
    void completeRegisteredEnrollment_withCompletedStatus_throws() {
        CourseEnrollment completed = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.completeRegisteredEnrollment(completed, List.of(completed))
        );
    }

    @Test
    void recommendPersonalizedLearningPath_withUnknownStrategy_defaultsToNextStep() {
        CourseEnrollment completedBeginner = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-01-B",
                "Clean Code for Alumni Developers",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );

        LearningPathResult result = learningPathService.recommendPersonalizedLearningPath(
                "Unknown Strategy",
                List.of(completedBeginner)
        );

        assertAll(
                () -> assertFalse(result.getRecommendedCourses().isEmpty()),
                () -> assertEquals(CourseLevel.INTERMEDIATE, result.getRecommendedCourses().get(0).getLevel()),
                () -> assertTrue(result.isPersonalizedPath())
        );
    }

    @Test
    void browseCourses_afterAllLevelsComplete_throws() {
        List<CourseEnrollment> history = List.of(
                completed("C-01-B", "Software Construction", CourseLevel.BEGINNER),
                completed("C-01-I", "Software Construction", CourseLevel.INTERMEDIATE),
                completed("C-01-A", "Software Construction", CourseLevel.ADVANCED)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.browseCourses("Computing", "Software Construction", history)
        );
    }

    private CourseEnrollment completed(String courseId, String skillFocus, CourseLevel level) {
        return new CourseEnrollment(
                "student@taylors.edu.my",
                courseId,
                courseId + " title",
                skillFocus,
                level,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );
    }
}
