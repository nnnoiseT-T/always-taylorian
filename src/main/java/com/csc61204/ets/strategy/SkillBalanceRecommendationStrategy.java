package com.csc61204.ets.strategy;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Fills missing levels within a domain to balance the alumni profile. */
public class SkillBalanceRecommendationStrategy implements PersonalizedLearningPathStrategy {

    @Override
    public String getStrategyLabel() {
        return "Skill Balance";
    }

    @Override
    public List<CourseRecommendation> recommend(List<Course> allCourses, List<CourseEnrollment> enrollmentHistory) {
        if (!PersonalizedPathSupport.hasCompletedCourses(enrollmentHistory)) {
            return List.of();
        }

        Optional<String> dominantDomain = PersonalizedPathSupport.dominantDomainByCompletedCourseCount(
                enrollmentHistory
        );
        if (dominantDomain.isEmpty()) {
            return List.of();
        }

        String domain = dominantDomain.get();
        List<PersonalizedPathSupport.SkillBalanceGap> gaps = PersonalizedPathSupport.findAllSkillBalanceGapsInDomain(
                domain,
                enrollmentHistory
        );
        if (gaps.isEmpty()) {
            return List.of();
        }

        CourseLevel targetLevel = gaps.get(0).targetLevel();
        Set<String> excludedCourseIds = PersonalizedPathSupport.excludedCourseIds(enrollmentHistory);
        List<CourseRecommendation> recommendations = new ArrayList<>();

        for (PersonalizedPathSupport.SkillBalanceGap gap : gaps) {
            PersonalizedPathSupport.findAvailableCourse(
                    allCourses,
                    gap.skillFocus(),
                    gap.targetLevel(),
                    excludedCourseIds
            ).ifPresent(course -> recommendations.add(new CourseRecommendation(
                    course,
                    buildReason(domain, gap.skillFocus(), targetLevel)
            )));
        }

        return recommendations;
    }

    private String buildReason(String domain, String skillFocus, CourseLevel targetLevel) {
        return "You have completed the most courses in "
                + domain
                + ". Balance this area with "
                + targetLevel.displayName()
                + " in "
                + skillFocus
                + ".";
    }
}
