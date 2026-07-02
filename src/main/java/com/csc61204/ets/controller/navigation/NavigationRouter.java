package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.LearningPathResult;

/** Cross-role navigation callbacks. */
public interface NavigationRouter {

    void showLoginScreen();

    void showHomeScreen();

    void showAdminDashboard();

    void showLecturerDashboard();

    void showMyCoursesScreen();

    void showSkillProfileScreen();

    void showCourseSelectionScreen();

    void showLearningPathStrategyScreen();

    void showCourseBrowseScreen(LearningPathResult result);

    void showPersonalizedLearningPathScreen(LearningPathResult result);

    void showEnrollmentResultScreen(CourseEnrollment enrollment);

    void showEnrollmentDetailScreen(CourseEnrollment enrollment);

    void logout();
}
