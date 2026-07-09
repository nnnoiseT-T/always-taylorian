package com.csc61204.ets;

import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.support.DatabaseTestSupport;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.service.AlumniMilestoneService;
import com.csc61204.ets.service.LearningPathService;
import com.csc61204.ets.strategy.PersonalizedPathSupport;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Smoke tests for browse rules and personalised recommendation strategies. */
class LearningPathServiceSmokeTest extends DatabaseTestSupport {

    @Test
    void browseCourses_withNoHistory_offersBeginnerOnly() {
        LearningPathService learningPathService = createService();

        var result = learningPathService.browseCourses(
                "Computing",
                "Software Construction",
                List.of()
        );

        assertNotNull(result);
        assertEquals(1, result.getRecommendedCourses().size());
        assertEquals(CourseLevel.BEGINNER, result.getRecommendedCourses().get(0).getLevel());
        assertFalse(result.isPersonalizedPath());
    }

    @Test
    void browseCourses_afterBeginnerComplete_offersIntermediateOnly() {
        LearningPathService learningPathService = createService();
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

        var result = learningPathService.browseCourses(
                "Computing",
                "Software Construction",
                List.of(completedBeginner)
        );

        assertEquals(1, result.getRecommendedCourses().size());
        assertEquals(CourseLevel.INTERMEDIATE, result.getRecommendedCourses().get(0).getLevel());
    }

    @Test
    void nextStep_withNoHistory_returnsNoRecommendations() {
        LearningPathService learningPathService = createService();

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.recommendPersonalizedLearningPath("Next Step", List.of())
        );
    }

    @Test
    void exploreNew_withNoHistory_returnsNoRecommendations() {
        LearningPathService learningPathService = createService();

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.recommendPersonalizedLearningPath("Explore New", List.of())
        );
    }

    @Test
    void skillBalance_withNoHistory_returnsNoRecommendations() {
        LearningPathService learningPathService = createService();

        assertThrows(
                IllegalArgumentException.class,
                () -> learningPathService.recommendPersonalizedLearningPath("Skill Balance", List.of())
        );
    }

    @Test
    void exploreNew_afterComputingComplete_recommendsOtherDomainsNotMoreComputing() {
        LearningPathService learningPathService = createService();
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

        var result = learningPathService.recommendPersonalizedLearningPath(
                "Explore New",
                List.of(completedBeginner)
        );

        assertFalse(result.getRecommendedCourses().isEmpty());
        assertTrue(result.getRecommendedCourses().stream().allMatch(course -> course.getLevel() == CourseLevel.BEGINNER));
        assertTrue(result.getRecommendedCourses().stream()
                .noneMatch(course -> SkillDomainCatalog.COMPUTING.equals(course.getDomain())));

        int expectedBeginnersInUnexploredDomains = PersonalizedPathSupport.unexploredDomains(List.of(completedBeginner))
                .stream()
                .mapToInt(domain -> SkillDomainCatalog.listSkillFocusesForDomain(domain).size())
                .sum();
        assertEquals(expectedBeginnersInUnexploredDomains, result.getRecommendedCourses().size());
    }

    @Test
    void nextStep_withMultipleFocuses_recommendsNextLevelForEachFocus() {
        LearningPathService learningPathService = createService();
        CourseEnrollment softwareIntermediate = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-01-I",
                "Design Patterns in Practice",
                "Software Construction",
                CourseLevel.INTERMEDIATE,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now().minusDays(2)
        );
        CourseEnrollment webBeginner = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-02-B",
                "Modern Web Foundations",
                "Web Development Technologies",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );

        var result = learningPathService.recommendPersonalizedLearningPath(
                "Next Step",
                List.of(softwareIntermediate, webBeginner)
        );

        assertEquals(2, result.getRecommendedCourses().size());
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Software Construction".equals(course.getSkillFocus())
                        && course.getLevel() == CourseLevel.ADVANCED));
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Web Development Technologies".equals(course.getSkillFocus())
                        && course.getLevel() == CourseLevel.INTERMEDIATE));
    }

    @Test
    void skillBalance_inDominantDomain_recommendsAllBeginnerGaps() {
        LearningPathService learningPathService = createService();
        CourseEnrollment softwareIntermediate = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-01-I",
                "Design Patterns in Practice",
                "Software Construction",
                CourseLevel.INTERMEDIATE,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now().minusDays(2)
        );
        CourseEnrollment webBeginner = new CourseEnrollment(
                "student@taylors.edu.my",
                "C-02-B",
                "Modern Web Foundations",
                "Web Development Technologies",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );

        var result = learningPathService.recommendPersonalizedLearningPath(
                "Skill Balance",
                List.of(softwareIntermediate, webBeginner)
        );

        assertEquals(4, result.getRecommendedCourses().size());
        assertTrue(result.getRecommendedCourses().stream().allMatch(course -> course.getLevel() == CourseLevel.BEGINNER));
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Software Construction".equals(course.getSkillFocus())));
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Software Testing".equals(course.getSkillFocus())));
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Data Analytics".equals(course.getSkillFocus())));
        assertTrue(result.getRecommendedCourses().stream()
                .anyMatch(course -> "Cybersecurity".equals(course.getSkillFocus())));
    }

    @Test
    void skillBalance_whenAllBeginnersDone_recommendsAllIntermediateGaps() {
        LearningPathService learningPathService = createService();
        List<CourseEnrollment> history = List.of(
                completed("C-01-B", "Software Construction", CourseLevel.BEGINNER),
                completed("C-01-I", "Software Construction", CourseLevel.INTERMEDIATE),
                completed("C-02-B", "Web Development Technologies", CourseLevel.BEGINNER),
                completed("C-03-B", "Software Testing", CourseLevel.BEGINNER),
                completed("C-04-B", "Data Analytics", CourseLevel.BEGINNER),
                completed("C-05-B", "Cybersecurity", CourseLevel.BEGINNER)
        );

        var result = learningPathService.recommendPersonalizedLearningPath("Skill Balance", history);

        assertEquals(4, result.getRecommendedCourses().size());
        assertTrue(result.getRecommendedCourses().stream().allMatch(course -> course.getLevel() == CourseLevel.INTERMEDIATE));
        assertTrue(result.getRecommendedCourses().stream()
                .noneMatch(course -> "Software Construction".equals(course.getSkillFocus())));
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

    @Test
    void nextStep_afterBeginnerComplete_suggestsIntermediateInSameFocus() {
        LearningPathService learningPathService = createService();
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

        var result = learningPathService.recommendPersonalizedLearningPath(
                "Next Step",
                List.of(completedBeginner)
        );

        assertEquals(CourseLevel.INTERMEDIATE, result.getRecommendedCourses().get(0).getLevel());
        assertEquals("Software Construction", result.getRecommendedCourses().get(0).getSkillFocus());
    }

    private LearningPathService createService() {
        return new LearningPathService(
                new CourseRepository(),
                new com.csc61204.ets.repository.CourseEnrollmentRepository(),
                new AlumniMilestoneService(),
                new MilestoneNotifier()
        );
    }
}
