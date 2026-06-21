package com.csc61204.ets.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Learning path result. */
public class LearningPathResult {

    private final List<Course> recommendedCourses;
    private final String skillDomain;
    private final String skillFocus;
    private final String summaryMessage;
    private final String recommendationDetails;
    private final String strategyName;
    private final Map<String, String> courseReasonsById;

    public LearningPathResult(
            String skillDomain,
            String skillFocus,
            List<Course> recommendedCourses,
            String summaryMessage,
            String recommendationDetails
    ) {
        this(skillDomain, skillFocus, recommendedCourses, summaryMessage, recommendationDetails, null, Map.of());
    }

    public LearningPathResult(
            String skillDomain,
            String skillFocus,
            List<Course> recommendedCourses,
            String summaryMessage,
            String recommendationDetails,
            String strategyName,
            Map<String, String> courseReasonsById
    ) {
        this.skillDomain = skillDomain;
        this.skillFocus = skillFocus;
        this.recommendedCourses = List.copyOf(recommendedCourses);
        this.summaryMessage = summaryMessage;
        this.recommendationDetails = recommendationDetails;
        this.strategyName = strategyName;
        this.courseReasonsById = courseReasonsById == null
                ? Map.of()
                : Map.copyOf(new LinkedHashMap<>(courseReasonsById));
    }

    public String getSkillDomain() {
        return skillDomain;
    }

    public String getSkillFocus() {
        return skillFocus;
    }

    public List<Course> getRecommendedCourses() {
        return recommendedCourses;
    }

    public String getSummaryMessage() {
        return summaryMessage;
    }

    public String getRecommendationDetails() {
        return recommendationDetails;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public Map<String, String> getCourseReasonsById() {
        return courseReasonsById;
    }

    public boolean isPersonalizedPath() {
        return strategyName != null && !strategyName.isBlank();
    }

    public String getReasonForCourse(Course course) {
        if (course == null) {
            return "";
        }
        return courseReasonsById.getOrDefault(course.getId(), "");
    }
}
