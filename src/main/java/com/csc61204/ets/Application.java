package com.csc61204.ets;

import com.csc61204.ets.controller.LearningController;
import com.csc61204.ets.observer.MilestoneNotifier;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.repository.UserRepository;
import com.csc61204.ets.service.AlumniMilestoneService;
import com.csc61204.ets.service.AdminCatalogService;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.service.CategoryContentService;
import com.csc61204.ets.service.GeminiRagAdviceService;
import com.csc61204.ets.service.LearningPathService;
import com.csc61204.ets.service.SkillProfileService;
import com.csc61204.ets.view.MainFrame;

import javax.swing.SwingUtilities;

/** Application entry point and dependency wiring for the Swing MVC stack. */
public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Repositories
            CourseRepository courseRepository = new CourseRepository();
            UserRepository userRepository = new UserRepository();
            CategoryRepository categoryRepository = new CategoryRepository();
            CourseEnrollmentRepository enrollmentRepository = new CourseEnrollmentRepository();

            // Services
            AuthService authService = new AuthService(userRepository, categoryRepository);
            CategoryContentService categoryContentService = new CategoryContentService();
            AdminCatalogService adminCatalogService = new AdminCatalogService(
                    categoryRepository,
                    courseRepository,
                    enrollmentRepository,
                    userRepository,
                    categoryContentService
            );
            MilestoneNotifier milestoneNotifier = new MilestoneNotifier();
            AlumniMilestoneService alumniMilestoneService = new AlumniMilestoneService();
            LearningPathService learningPathService = new LearningPathService(
                    courseRepository,
                    enrollmentRepository,
                    alumniMilestoneService,
                    milestoneNotifier
            );
            GeminiRagAdviceService geminiRagAdviceService = new GeminiRagAdviceService();
            SkillProfileService skillProfileService = new SkillProfileService(alumniMilestoneService);

            // View + controller
            MainFrame mainFrame = new MainFrame();
            LearningController learningController = new LearningController(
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

            learningController.showLoginScreen();
        });
    }
}
