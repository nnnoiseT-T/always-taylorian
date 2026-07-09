package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningPathServiceQueryTest extends DatabaseTestSupport {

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
    void listCoursesByCategory_returnsThreeLevels() {
        assertEquals(3, learningPathService.listCoursesByCategory("Software Construction").size());
    }

    @Test
    void browseCourses_excludesAlreadyRegisteredCourse() {
        CourseEnrollment registered = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-01-B",
                "Clean Code for Alumni Developers",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "Registered",
                "Details",
                LocalDateTime.now()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.browseCourses(
                        "Computing",
                        "Software Construction",
                        List.of(registered)
                )
        );
    }

    @Test
    void updateCourseDescription_withMissingCategory_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.updateCourseDescription("", CourseLevel.BEGINNER, "desc")
        );
    }

    @Test
    void findCourseById_returnsSeededCourse() {
        assertTrue(learningPathService.findCourseById("C-01-B").isPresent());
    }
}
