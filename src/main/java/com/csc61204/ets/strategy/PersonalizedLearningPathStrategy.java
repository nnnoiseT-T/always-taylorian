package com.csc61204.ets.strategy;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseRecommendation;

import java.util.List;

/** Strategy contract for alumni course recommendations. */
public interface PersonalizedLearningPathStrategy {

    /** Returns the label shown in the strategy picker. */
    String getStrategyLabel();

    /** Builds ranked recommendations from catalog courses and enrollment history. */
    List<CourseRecommendation> recommend(List<Course> allCourses, List<CourseEnrollment> enrollmentHistory);
}
