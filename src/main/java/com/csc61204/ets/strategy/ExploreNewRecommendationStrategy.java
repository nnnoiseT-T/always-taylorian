package com.csc61204.ets.strategy;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Recommends every available beginner course in each skill domain not yet completed. */
public class ExploreNewRecommendationStrategy implements PersonalizedLearningPathStrategy {

    @Override
    public String getStrategyLabel() {
        return "Explore New";
    }

    @Override
    public List<CourseRecommendation> recommend(List<Course> allCourses, List<CourseEnrollment> enrollmentHistory) {
        if (!PersonalizedPathSupport.hasCompletedCourses(enrollmentHistory)) {
            return List.of();
        }

        Set<String> excludedCourseIds = PersonalizedPathSupport.excludedCourseIds(enrollmentHistory);
        List<CourseRecommendation> recommendations = new ArrayList<>();
        Set<String> addedCourseIds = new LinkedHashSet<>();

        for (String domain : PersonalizedPathSupport.unexploredDomains(enrollmentHistory)) {
            for (String skillFocus : SkillDomainCatalog.listSkillFocusesForDomain(domain)) {
                PersonalizedPathSupport.findAvailableCourse(
                        allCourses,
                        skillFocus,
                        CourseLevel.BEGINNER,
                        excludedCourseIds
                ).ifPresent(course -> {
                    if (addedCourseIds.add(course.getId())) {
                        recommendations.add(new CourseRecommendation(
                                course,
                                buildReason(domain, skillFocus)
                        ));
                    }
                });
            }
        }

        return recommendations;
    }

    private String buildReason(String domain, String skillFocus) {
        return "Broaden beyond your current domains: try " + skillFocus + " under " + domain + ".";
    }
}
