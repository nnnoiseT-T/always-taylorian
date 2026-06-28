package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.LearningPathResult;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.strategy.ExploreNewRecommendationStrategy;
import com.csc61204.ets.strategy.NextStepRecommendationStrategy;
import com.csc61204.ets.strategy.PersonalizedLearningPathStrategy;
import com.csc61204.ets.strategy.PersonalizedPathSupport;
import com.csc61204.ets.strategy.SkillBalanceRecommendationStrategy;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Course browsing, recommendations, and enrollment workflow. */
public class LearningPathService {

    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final AlumniMilestoneService alumniMilestoneService;
    private final MilestoneNotifier milestoneNotifier;

    public LearningPathService(
            CourseRepository courseRepository,
            CourseEnrollmentRepository enrollmentRepository,
            AlumniMilestoneService alumniMilestoneService,
            MilestoneNotifier milestoneNotifier
    ) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.alumniMilestoneService = alumniMilestoneService;
        this.milestoneNotifier = milestoneNotifier;
    }

    /** Lists courses available at the alumni's next level within a skill focus. */
    public LearningPathResult browseCourses(
            String skillDomain,
            String skillFocus,
            List<CourseEnrollment> enrollmentHistory
    ) {
        validateRequired(skillDomain, "Skill domain is required.");
        validateRequired(skillFocus, "Specific skill area is required.");
        if (!SkillDomainCatalog.domainContainsSkillFocus(skillDomain, skillFocus)) {
            throw new IllegalArgumentException(skillFocus + " is not part of " + skillDomain + ".");
        }

        CourseLevel selectableLevel = LearningPathLevelRules.resolveNextSelectableLevel(skillFocus, enrollmentHistory);
        if (selectableLevel == null) {
            throw new IllegalArgumentException(
                    "You have completed all available course levels in " + skillFocus + "."
            );
        }

        Set<String> excludedCourseIds = PersonalizedPathSupport.excludedCourseIds(enrollmentHistory);
        List<Course> availableCourses = courseRepository.findByCategory(skillFocus).stream()
                .filter(course -> course.getLevel() == selectableLevel)
                .filter(course -> !excludedCourseIds.contains(course.getId()))
                .sorted(Comparator.comparing(Course::getTitle))
                .toList();
        if (availableCourses.isEmpty()) {
            throw new IllegalArgumentException(
                    "No "
                            + selectableLevel.displayName()
                            + " courses are available for "
                            + skillFocus
                            + " right now."
            );
        }

        String summary = selectableLevel.displayName()
                + " course(s) available in "
                + skillFocus
                + " under "
                + skillDomain
                + " ("
                + availableCourses.size()
                + ").";
        String details = LearningPathDetailFormatter.buildBrowseDetails(
                skillDomain,
                skillFocus,
                selectableLevel,
                availableCourses,
                enrollmentHistory
        );
        return new LearningPathResult(skillDomain, skillFocus, availableCourses, summary, details);
    }

    /** Applies a strategy to recommend the next courses. */
    public LearningPathResult recommendPersonalizedLearningPath(
            String strategyLabel,
            List<CourseEnrollment> enrollmentHistory
    ) {
        PersonalizedLearningPathStrategy strategy = resolvePersonalizedStrategy(strategyLabel);
        List<Course> allCourses = courseRepository.findAll();
        List<CourseRecommendation> recommendations = strategy.recommend(allCourses, enrollmentHistory);

        if (recommendations.isEmpty()) {
            throw new IllegalArgumentException(
                    "No new course recommendations are available with the "
                            + strategy.getStrategyLabel()
                            + " strategy right now."
            );
        }

        List<Course> courses = recommendations.stream()
                .map(CourseRecommendation::getCourse)
                .toList();
        Map<String, String> reasonsById = new LinkedHashMap<>();
        for (CourseRecommendation recommendation : recommendations) {
            reasonsById.put(recommendation.getCourse().getId(), recommendation.getReason());
        }

        long completedCount = enrollmentHistory.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        String summary = "Always Taylorian recommends "
                + courses.size()
                + " course(s) using the "
                + strategy.getStrategyLabel()
                + " strategy.";
        String details = LearningPathDetailFormatter.buildPersonalizedDetails(
                strategy.getStrategyLabel(),
                recommendations,
                completedCount
        );
        return new LearningPathResult(
                "Personalised",
                "Based on your learning history",
                courses,
                summary,
                details,
                strategy.getStrategyLabel(),
                reasonsById
        );
    }

    public java.util.Optional<Course> findCourseById(String courseId) {
        return courseRepository.findById(courseId);
    }

    /** Creates an in-memory registration before persistence. */
    public CourseEnrollment registerForCourse(String alumniEmail, Course course) {
        validateRequired(alumniEmail, "Alumni email is required.");
        if (course == null) {
            throw new IllegalArgumentException("Course is required.");
        }
        if (enrollmentRepository.hasEnrollmentForCourse(alumniEmail, course.getId())) {
            throw new IllegalArgumentException(
                    "You are already enrolled in or have completed " + course.getTitle() + "."
            );
        }

        return new CourseEnrollment(
                alumniEmail.trim(),
                course.getId(),
                course.getTitle(),
                course.getCategory(),
                course.getLevel(),
                EnrollmentStatus.REGISTERED,
                "Registered for " + course.getTitle() + ". Complete the module from My Courses to unlock your milestone.",
                "Skills focus: " + course.getSkillsTaught() + "\nOutcome: " + course.getLearningOutcome(),
                LocalDateTime.now()
        );
    }

    /** Marks an enrollment complete and triggers milestone notification. */
    public CourseEnrollment completeRegisteredEnrollment(
            CourseEnrollment registeredEnrollment,
            List<CourseEnrollment> enrollmentHistory
    ) {
        if (registeredEnrollment == null) {
            throw new IllegalArgumentException("Enrollment is required.");
        }
        if (registeredEnrollment.getStatus() != EnrollmentStatus.REGISTERED) {
            throw new IllegalArgumentException("Only active enrollments can be marked complete.");
        }

        String milestone = alumniMilestoneService.buildCompletionMilestoneMessage(
                new CourseEnrollment(
                        registeredEnrollment.getAlumniEmail(),
                        registeredEnrollment.getCourseId(),
                        registeredEnrollment.getCourseTitle(),
                        registeredEnrollment.getCategory(),
                        registeredEnrollment.getLevel(),
                        EnrollmentStatus.COMPLETED,
                        "",
                        "",
                        LocalDateTime.now()
                )
        );
        String details = LearningPathDetailFormatter.buildCompletionDetails(
                registeredEnrollment,
                enrollmentHistory,
                milestone
        );

        CourseEnrollment completed = new CourseEnrollment(
                registeredEnrollment.getId(),
                registeredEnrollment.getAlumniEmail(),
                registeredEnrollment.getCourseId(),
                registeredEnrollment.getCourseTitle(),
                registeredEnrollment.getCategory(),
                registeredEnrollment.getLevel(),
                EnrollmentStatus.COMPLETED,
                milestone,
                details,
                LocalDateTime.now()
        );
        milestoneNotifier.notifyMilestone(completed);
        return completed;
    }

    /** Returns all course levels for a skill focus. */
    public List<Course> listCoursesByCategory(String category) {
        return courseRepository.findByCategory(category);
    }

    public java.util.Optional<Course> findCourseByCategoryAndLevel(String category, CourseLevel level) {
        return courseRepository.findByCategoryAndLevel(category, level).stream().findFirst();
    }

    /** Updates the alumni-facing description for a catalog course. */
    public void updateCourseDescription(String category, CourseLevel level, String description) {
        validateRequired(category, "Course category is required.");
        if (level == null) {
            throw new IllegalArgumentException("Course level is required.");
        }
        Course course = courseRepository.findByCategoryAndLevel(category.trim(), level).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No catalog course exists for " + level.displayName() + " in " + category + "."
                ));
        courseRepository.updateDescription(course.getId(), normalizeOptional(description));
    }

    private PersonalizedLearningPathStrategy resolvePersonalizedStrategy(String strategyLabel) {
        if ("Skill Balance".equals(strategyLabel)) {
            return new SkillBalanceRecommendationStrategy();
        }
        if ("Explore New".equals(strategyLabel)) {
            return new ExploreNewRecommendationStrategy();
        }
        return new NextStepRecommendationStrategy();
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private String normalizeOptional(String value) {
        return value == null ? "" : value.trim();
    }
}
