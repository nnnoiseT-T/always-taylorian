package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.controller.support.UserDialogs;
import com.csc61204.ets.model.User;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.service.AdminCatalogService;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.service.CategoryContentService;
import com.csc61204.ets.service.GeminiRagAdviceService;
import com.csc61204.ets.service.LearningPathService;
import com.csc61204.ets.service.SkillProfileService;
import com.csc61204.ets.view.MainFrame;

import javax.swing.JPanel;

/** Shared services and session state for navigation. */
public final class NavigationContext {

    public final AuthService authService;
    public final AdminCatalogService adminCatalogService;
    public final CategoryContentService categoryContentService;
    public final LearningPathService learningPathService;
    public final SkillProfileService skillProfileService;
    public final CourseEnrollmentRepository enrollmentRepository;
    public final GeminiRagAdviceService geminiRagAdviceService;
    public final MilestoneNotifier milestoneNotifier;
    public final MainFrame mainFrame;
    public final UserDialogs dialogs;

    private User currentUser;
    private String currentLecturerSkillFocus;

    public NavigationContext(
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
        this.authService = authService;
        this.adminCatalogService = adminCatalogService;
        this.categoryContentService = categoryContentService;
        this.learningPathService = learningPathService;
        this.skillProfileService = skillProfileService;
        this.enrollmentRepository = enrollmentRepository;
        this.geminiRagAdviceService = geminiRagAdviceService;
        this.milestoneNotifier = milestoneNotifier;
        this.mainFrame = mainFrame;
        this.dialogs = new UserDialogs(mainFrame);
    }

    public User currentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public String lecturerSkillFocus() {
        return currentLecturerSkillFocus;
    }

    public void setLecturerSkillFocus(String skillFocus) {
        this.currentLecturerSkillFocus = skillFocus;
    }

    public void clearSession() {
        currentUser = null;
        currentLecturerSkillFocus = null;
    }

    public void showPanel(JPanel panel) {
        mainFrame.showPanel(panel);
    }
}
