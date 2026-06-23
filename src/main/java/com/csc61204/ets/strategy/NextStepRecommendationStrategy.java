package com.csc61204.ets.strategy;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Recommends the next level within each active skill focus. */
public class NextStepRecommendationStrategy implements PersonalizedLearningPathStrategy {

    @Override
    public String getStrategyLabel() {
        return "Next Step";
    }

    @Override
    public List<CourseRecommendation> recommend(List<Course> allCourses, List<CourseEnrollment> enrollmentHistory) {
        if (!PersonalizedPathSupport.hasCompletedCourses(enrollmentHistory)) {
            return List.of();
        }

        Set<String> excludedCourseIds = PersonalizedPathSupport.excludedCourseIds(enrollmentHistory);
        Map<String, CourseLevel> highestCompletedByFocus = PersonalizedPathSupport.highestCompletedLevelByFocus(
                enrollmentHistory
        );
        List<CourseRecommendation> recommendations = new ArrayList<>();
        Set<String> addedCourseIds = new LinkedHashSet<>();

        List<String> studiedFocuses = highestCompletedByFocus.keySet().stream()
                .sorted(Comparator
                        .comparing((String focus) -> PersonalizedPathSupport.lastActivityInFocus(enrollmentHistory, focus))
                        .reversed()
                        .thenComparing(focus -> focus))
                .toList();

        for (String skillFocus : studiedFocuses) {
            if (recommendations.size() >= PersonalizedPathSupport.maxRecommendations()) {
                break;
            }
            if (PersonalizedPathSupport.hasActiveRegistrationInFocus(enrollmentHistory, skillFocus)) {
                continue;
            }

            CourseLevel highestCompleted = highestCompletedByFocus.get(skillFocus);
            CourseLevel nextLevel = PersonalizedPathSupport.nextLevel(highestCompleted);
            if (nextLevel == null) {
                continue;
            }

            PersonalizedPathSupport.findAvailableCourse(allCourses, skillFocus, nextLevel, excludedCourseIds)
                    .ifPresent(course -> addRecommendation(
                            recommendations,
                            addedCourseIds,
                            course,
                            "You completed "
                                    + highestCompleted.displayName()
                                    + " in "
                                    + skillFocus
                                    + ". Your next step is "
                                    + nextLevel.displayName()
                                    + "."
                    ));
        }

        return recommendations;
    }

    private void addRecommendation(
            List<CourseRecommendation> recommendations,
            Set<String> addedCourseIds,
            Course course,
            String reason
    ) {
        if (!addedCourseIds.add(course.getId())) {
            return;
        }
        recommendations.add(new CourseRecommendation(course, reason));
    }
}
