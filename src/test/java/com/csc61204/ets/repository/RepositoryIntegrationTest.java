package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryIntegrationTest extends DatabaseTestSupport {

    private UserRepository userRepository;
    private CourseRepository courseRepository;
    private CourseEnrollmentRepository enrollmentRepository;
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        categoryRepository = new CategoryRepository();
        new AuthService(userRepository, categoryRepository);
        courseRepository = new CourseRepository();
        enrollmentRepository = new CourseEnrollmentRepository();
    }

    @Test
    void userRepository_saveAndFindByEmail() {
        String email = "repo.user." + UUID.randomUUID() + "@taylors.edu.my";
        User user = new User(UserRole.STUDENT, "Repo User", email, "R001", "N/A", "hash");

        userRepository.save(user);

        assertTrue(userRepository.findByEmail(email).isPresent());
    }

    @Test
    void courseRepository_findByDomain_returnsComputingCourses() {
        List<Course> courses = courseRepository.findByDomain("Computing");

        assertAll(
                () -> assertFalse(courses.isEmpty()),
                () -> assertTrue(courses.stream().allMatch(course -> "Computing".equals(course.getDomain())))
        );
    }

    @Test
    void courseEnrollmentRepository_saveAndListByAlumniEmail() {
        String email = "enroll.repo." + UUID.randomUUID() + "@taylors.edu.my";
        CourseEnrollment enrollment = new CourseEnrollment(
                email,
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        );

        enrollmentRepository.save(enrollment);

        assertEquals(1, enrollmentRepository.findByAlumniEmail(email).size());
    }

    @Test
    void courseEnrollmentRepository_hasEnrollmentForCourse_detectsSavedRecord() {
        String email = "active.repo." + UUID.randomUUID() + "@taylors.edu.my";
        enrollmentRepository.save(new CourseEnrollment(
                email,
                "C-02-B",
                "Course",
                "Web Development Technologies",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        ));

        assertTrue(enrollmentRepository.hasEnrollmentForCourse(email, "C-02-B"));
    }

    @Test
    void courseEnrollmentRepository_countCompletedByAlumniEmail() {
        String email = "completed.repo." + UUID.randomUUID() + "@taylors.edu.my";
        enrollmentRepository.save(new CourseEnrollment(
                email,
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "msg",
                "details",
                LocalDateTime.now()
        ));

        assertEquals(1, enrollmentRepository.countCompletedByAlumniEmail(email));
    }

    @Test
    void categoryRepository_findAllOfferings_includesSoftwareConstruction() {
        var offerings = categoryRepository.findAllOfferings();

        assertTrue(offerings.stream()
                .anyMatch(offering -> "Software Construction".equalsIgnoreCase(offering.getSkillFocus())));
    }

    @Test
    void courseRepository_updateDescription_persistsChange() {
        courseRepository.updateDescription("C-01-B", "Updated from repository test");

        Course updated = courseRepository.findById("C-01-B").orElseThrow();
        assertEquals("Updated from repository test", updated.getDescription());
    }

    @Test
    void userRepository_deleteByEmail_removesUser() {
        String email = "delete.user." + UUID.randomUUID() + "@taylors.edu.my";
        userRepository.save(new User(UserRole.STUDENT, "Delete Me", email, "D001", "N/A", "hash"));

        assertTrue(userRepository.deleteByEmail(email));
        assertFalse(userRepository.findByEmail(email).isPresent());
    }

    @Test
    void courseEnrollmentRepository_findRegisteredByAlumniEmail() {
        String email = "registered.repo." + UUID.randomUUID() + "@taylors.edu.my";
        enrollmentRepository.save(new CourseEnrollment(
                email,
                "C-03-B",
                "Course",
                "Software Testing",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        ));

        assertEquals(1, enrollmentRepository.findRegisteredByAlumniEmail(email).size());
    }

    @Test
    void courseEnrollmentRepository_update_persistsStatusChange() {
        String email = "update.repo." + UUID.randomUUID() + "@taylors.edu.my";
        CourseEnrollment enrollment = new CourseEnrollment(
                email,
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        );
        long id = enrollmentRepository.save(enrollment);
        enrollment = new CourseEnrollment(
                id,
                email,
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "details",
                LocalDateTime.now()
        );

        enrollmentRepository.update(enrollment);

        assertEquals(
                EnrollmentStatus.COMPLETED,
                enrollmentRepository.findById(id).orElseThrow().getStatus()
        );
    }

    @Test
    void courseEnrollmentRepository_findByCategory() {
        String category = "Software Construction";
        String email = "category.repo." + UUID.randomUUID() + "@taylors.edu.my";
        enrollmentRepository.save(new CourseEnrollment(
                email,
                "C-01-B",
                "Course",
                category,
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "msg",
                "details",
                LocalDateTime.now()
        ));

        assertFalse(enrollmentRepository.findByCategory(category).isEmpty());
    }

    @Test
    void courseRepository_ensureOfferingCourses_createsThreeLevels() {
        String skillFocus = "Custom Offering " + UUID.randomUUID();

        courseRepository.ensureOfferingCourses(SkillDomainCatalog.COMPUTING, skillFocus, "Custom Course");

        assertAll(
                () -> assertFalse(courseRepository.findByCategoryAndLevel(skillFocus, CourseLevel.BEGINNER).isEmpty()),
                () -> assertFalse(courseRepository.findByCategoryAndLevel(skillFocus, CourseLevel.INTERMEDIATE).isEmpty()),
                () -> assertFalse(courseRepository.findByCategoryAndLevel(skillFocus, CourseLevel.ADVANCED).isEmpty())
        );
    }

    @Test
    void courseRepository_findById_withBlankId_returnsEmpty() {
        assertFalse(courseRepository.findById("  ").isPresent());
    }
}
