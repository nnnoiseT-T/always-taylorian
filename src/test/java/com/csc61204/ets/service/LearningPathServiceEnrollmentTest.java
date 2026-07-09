package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.observer.MilestoneObserver;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningPathServiceEnrollmentTest extends DatabaseTestSupport {

    private LearningPathService learningPathService;
    private CourseRepository courseRepository;
    private CourseEnrollmentRepository enrollmentRepository;

    @BeforeEach
    void setUp() {
        courseRepository = new CourseRepository();
        enrollmentRepository = new CourseEnrollmentRepository();
        learningPathService = new LearningPathService(
                courseRepository,
                enrollmentRepository,
                new AlumniMilestoneService(),
                new MilestoneNotifier()
        );
    }

    @Test
    void registerForCourse_createsRegisteredEnrollment() {
        Course course = courseRepository.findById("C-01-B").orElseThrow();
        String alumniEmail = "enroll." + System.nanoTime() + "@taylors.edu.my";

        CourseEnrollment enrollment = learningPathService.registerForCourse(alumniEmail, course);

        assertAll(
                () -> assertEquals(EnrollmentStatus.REGISTERED, enrollment.getStatus()),
                () -> assertEquals(course.getId(), enrollment.getCourseId()),
                () -> assertTrue(enrollment.getMilestoneMessage().contains(course.getTitle()))
        );
    }

    @Test
    void registerForCourse_duplicateEnrollment_throws() {
        Course course = courseRepository.findById("C-01-B").orElseThrow();
        String alumniEmail = "duplicate." + System.nanoTime() + "@taylors.edu.my";
        CourseEnrollment first = learningPathService.registerForCourse(alumniEmail, course);
        enrollmentRepository.save(first);

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.registerForCourse(alumniEmail, course)
        );
    }

    @Test
    void completeRegisteredEnrollment_marksCompletedAndNotifiesObserver() {
        Course course = courseRepository.findById("C-01-B").orElseThrow();
        String alumniEmail = "complete." + System.nanoTime() + "@taylors.edu.my";
        CourseEnrollment registered = learningPathService.registerForCourse(alumniEmail, course);
        long id = enrollmentRepository.save(registered);
        CourseEnrollment persisted = new CourseEnrollment(
                id,
                registered.getAlumniEmail(),
                registered.getCourseId(),
                registered.getCourseTitle(),
                registered.getCategory(),
                registered.getLevel(),
                registered.getStatus(),
                registered.getMilestoneMessage(),
                registered.getRecommendationDetails(),
                registered.getEnrolledAt()
        );

        MilestoneNotifier notifier = new MilestoneNotifier();
        AtomicBoolean notified = new AtomicBoolean(false);
        notifier.addObserver(enrollment -> notified.set(true));
        LearningPathService service = new LearningPathService(
                courseRepository,
                enrollmentRepository,
                new AlumniMilestoneService(),
                notifier
        );

        CourseEnrollment completed = service.completeRegisteredEnrollment(persisted, List.of(persisted));

        assertAll(
                () -> assertEquals(EnrollmentStatus.COMPLETED, completed.getStatus()),
                () -> assertTrue(completed.getMilestoneMessage().contains("Bronze Medal")),
                () -> assertTrue(notified.get())
        );
    }

    @Test
    void findCourseByCategoryAndLevel_returnsCatalogCourse() {
        var course = learningPathService.findCourseByCategoryAndLevel("Software Construction", CourseLevel.BEGINNER);

        assertTrue(course.isPresent());
        assertEquals("C-01-B", course.get().getId());
    }

    @Test
    void updateCourseDescription_persistsNewDescription() {
        learningPathService.updateCourseDescription("Software Construction", CourseLevel.BEGINNER, "Updated description");

        Course updated = courseRepository.findById("C-01-B").orElseThrow();
        assertEquals("Updated description", updated.getDescription());
    }
}
