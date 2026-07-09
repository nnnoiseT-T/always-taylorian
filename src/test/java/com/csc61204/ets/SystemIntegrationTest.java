package com.csc61204.ets;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.repository.UserRepository;
import com.csc61204.ets.service.AdminCatalogService;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.service.CategoryContentService;
import com.csc61204.ets.service.GeminiRagAdviceService;
import com.csc61204.ets.service.LearningPathService;
import com.csc61204.ets.service.AlumniMilestoneService;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * System integration tests covering five assignment scenario categories:
 * authentication, enrollment workflow, recommendation strategies, admin catalog, and API fallback.
 */
class SystemIntegrationTest extends DatabaseTestSupport {

    private AuthService authService;
    private LearningPathService learningPathService;
    private CourseEnrollmentRepository enrollmentRepository;
    private CourseRepository courseRepository;
    private AdminCatalogService adminCatalogService;
    private GeminiRagAdviceService geminiRagAdviceService;

    @BeforeEach
    void setUp() {
        UserRepository userRepository = new UserRepository();
        CategoryRepository categoryRepository = new CategoryRepository();
        authService = new AuthService(userRepository, categoryRepository);
        courseRepository = new CourseRepository();
        enrollmentRepository = new CourseEnrollmentRepository();
        learningPathService = new LearningPathService(
                courseRepository,
                enrollmentRepository,
                new AlumniMilestoneService(),
                new MilestoneNotifier()
        );
        adminCatalogService = new AdminCatalogService(
                categoryRepository,
                courseRepository,
                enrollmentRepository,
                userRepository,
                new CategoryContentService()
        );
        geminiRagAdviceService = new GeminiRagAdviceService();
    }

    @Test
    void systemTest_authenticationFlow_loginRegisterAndRelogin() {
        String email = "system.auth." + UUID.randomUUID() + "@taylors.edu.my";

        assertTrue(authService.login(AppBranding.DEFAULT_ADMIN_EMAIL, "admin123").isPresent());

        authService.registerAlumni("System Alumni", email, "SYS-001", "secret12", "secret12");

        assertAll(
                () -> assertTrue(authService.login(email, "secret12").isPresent()),
                () -> assertEquals(UserRole.STUDENT, authService.login(email, "secret12").orElseThrow().getRole()),
                () -> assertFalse(authService.login(email, "wrong-password").isPresent())
        );
    }

    @Test
    void systemTest_enrollmentWorkflow_browseRegisterCompleteAndPersist() {
        String alumniEmail = "system.enroll." + UUID.randomUUID() + "@taylors.edu.my";
        Course beginnerCourse = courseRepository.findById("C-01-B").orElseThrow();

        var browseResult = learningPathService.browseCourses(
                SkillDomainCatalog.COMPUTING,
                "Software Construction",
                List.of()
        );
        CourseEnrollment registered = learningPathService.registerForCourse(alumniEmail, beginnerCourse);
        long enrollmentId = enrollmentRepository.save(registered);
        CourseEnrollment persisted = enrollmentRepository.findById(enrollmentId).orElseThrow();

        MilestoneNotifier notifier = new MilestoneNotifier();
        AtomicBoolean milestoneObserved = new AtomicBoolean(false);
        notifier.addObserver(enrollment -> milestoneObserved.set(true));
        LearningPathService completionService = new LearningPathService(
                courseRepository,
                enrollmentRepository,
                new AlumniMilestoneService(),
                notifier
        );
        CourseEnrollment completed = completionService.completeRegisteredEnrollment(persisted, List.of(persisted));
        enrollmentRepository.update(completed);

        assertAll(
                () -> assertFalse(browseResult.getRecommendedCourses().isEmpty()),
                () -> assertEquals(EnrollmentStatus.REGISTERED, persisted.getStatus()),
                () -> assertEquals(EnrollmentStatus.COMPLETED, completed.getStatus()),
                () -> assertTrue(completed.getMilestoneMessage().contains("Bronze Medal")),
                () -> assertTrue(milestoneObserved.get()),
                () -> assertEquals(1, enrollmentRepository.countCompletedByAlumniEmail(alumniEmail))
        );
    }

    @Test
    void systemTest_recommendationStrategy_nextStepAfterBeginnerComplete() {
        CourseEnrollment completedBeginner = new CourseEnrollment(
                "system.path@taylors.edu.my",
                "C-01-B",
                "Clean Code for Alumni Developers",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );

        var result = learningPathService.recommendPersonalizedLearningPath(
                "Next Step",
                List.of(completedBeginner)
        );

        assertAll(
                () -> assertTrue(result.isPersonalizedPath()),
                () -> assertEquals("Next Step", result.getStrategyName()),
                () -> assertEquals(CourseLevel.INTERMEDIATE, result.getRecommendedCourses().get(0).getLevel()),
                () -> assertEquals("Software Construction", result.getRecommendedCourses().get(0).getSkillFocus())
        );
    }

    @Test
    void systemTest_adminCatalog_createAndDeleteCustomOffering() {
        String offeringName = "System Offering " + UUID.randomUUID();

        adminCatalogService.createCourseOffering(
                SkillDomainCatalog.COMPUTING,
                offeringName,
                "reema@alwaystaylorian.edu"
        );

        assertTrue(adminCatalogService.listCourseOfferings().stream()
                .anyMatch(offering -> offering.getSkillFocus().equalsIgnoreCase(offeringName)));

        adminCatalogService.deleteCourseOffering(offeringName);

        assertFalse(adminCatalogService.listCourseOfferings().stream()
                .anyMatch(offering -> offering.getSkillFocus().equalsIgnoreCase(offeringName)));
    }

    @Test
    void systemTest_externalApiBoundary_geminiFallbackWithoutApiKey() {
        User alumni = new User(UserRole.STUDENT, "API Test", "api@test.edu", "API1", "N/A", "hash");
        List<CourseEnrollment> history = List.of(new CourseEnrollment(
                "api@test.edu",
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        ));

        String advice = geminiRagAdviceService.generateAdvice(alumni, history, "Offline guidance");

        assertAll(
                () -> assertNotNull(advice),
                () -> assertFalse(advice.isBlank()),
                () -> assertTrue(
                        advice.contains("Offline guidance")
                                || advice.contains("Gemini call failed")
                                || advice.contains("Learning Progress Overview")
                                || advice.contains("GEMINI_API_KEY"),
                        "Advice should either use fallback text or report missing API key safely"
                )
        );
    }
}
