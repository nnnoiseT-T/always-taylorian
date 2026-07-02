package com.csc61204.ets.controller;

import com.csc61204.ets.controller.navigation.AdminNavigationHandler;
import com.csc61204.ets.controller.navigation.AlumniNavigationHandler;
import com.csc61204.ets.controller.navigation.AuthNavigationHandler;
import com.csc61204.ets.controller.navigation.LecturerNavigationHandler;
import com.csc61204.ets.controller.navigation.NavigationContext;
import com.csc61204.ets.controller.navigation.NavigationRouter;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.LearningPathResult;
import com.csc61204.ets.observer.MilestoneDialogObserver;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.service.AdminCatalogService;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.service.CategoryContentService;
import com.csc61204.ets.service.GeminiRagAdviceService;
import com.csc61204.ets.service.LearningPathService;
import com.csc61204.ets.service.SkillProfileService;
import com.csc61204.ets.view.MainFrame;

/**
 * MVC controller facade that routes screen changes to role-specific handlers.
 * Implements {@link NavigationRouter} for alumni navigation callbacks.
 */
public final class LearningController implements NavigationRouter {

    private final NavigationContext ctx;
    private final AuthNavigationHandler authHandler;
    private final AlumniNavigationHandler alumniHandler;
    private final AdminNavigationHandler adminHandler;
    private final LecturerNavigationHandler lecturerHandler;

    public LearningController(
            AuthService authService,
            AdminCatalogService adminCatalogService,
            CategoryContentService categoryContentService,
            LearningPathService learningPathService,
            SkillProfileService skillProfileService,
            CourseEnrollmentRepository enrollmentRepository,
            GeminiRagAdviceService geminiRagAdviceService,
            MilestoneNotifier milestoneNotifier,
            MainFrame mainFrame
    ) {
        this.ctx = new NavigationContext(
                authService,
                adminCatalogService,
                categoryContentService,
                learningPathService,
                skillProfileService,
                enrollmentRepository,
                geminiRagAdviceService,
                milestoneNotifier,
                mainFrame
        );
        milestoneNotifier.addObserver(new MilestoneDialogObserver(mainFrame));

        this.authHandler = new AuthNavigationHandler(ctx, this);
        this.lecturerHandler = new LecturerNavigationHandler(ctx, this);
        this.alumniHandler = new AlumniNavigationHandler(ctx, this, lecturerHandler::showCourseDescription);
        this.adminHandler = new AdminNavigationHandler(ctx, this);
    }

    public void showLoginScreen() {
        authHandler.showLoginScreen();
    }

    @Override
    public void showHomeScreen() {
        alumniHandler.showHomeScreen();
    }

    @Override
    public void showAdminDashboard() {
        adminHandler.showAdminDashboard();
    }

    @Override
    public void showLecturerDashboard() {
        lecturerHandler.showLecturerDashboard();
    }

    @Override
    public void showMyCoursesScreen() {
        alumniHandler.showMyCoursesScreen();
    }

    @Override
    public void showSkillProfileScreen() {
        alumniHandler.showSkillProfileScreen();
    }

    @Override
    public void showCourseSelectionScreen() {
        alumniHandler.showCourseSelectionScreen();
    }

    @Override
    public void showLearningPathStrategyScreen() {
        alumniHandler.showLearningPathStrategyScreen();
    }

    @Override
    public void showCourseBrowseScreen(LearningPathResult result) {
        alumniHandler.showLearningPathScreen(result, this::showCourseSelectionScreen);
    }

    @Override
    public void showPersonalizedLearningPathScreen(LearningPathResult result) {
        alumniHandler.showLearningPathScreen(result, this::showLearningPathStrategyScreen);
    }

    @Override
    public void showEnrollmentResultScreen(CourseEnrollment enrollment) {
        alumniHandler.showEnrollmentResultScreen(enrollment);
    }

    @Override
    public void showEnrollmentDetailScreen(CourseEnrollment enrollment) {
        alumniHandler.showEnrollmentDetailScreen(enrollment);
    }

    @Override
    public void logout() {
        ctx.clearSession();
        showLoginScreen();
    }
}
