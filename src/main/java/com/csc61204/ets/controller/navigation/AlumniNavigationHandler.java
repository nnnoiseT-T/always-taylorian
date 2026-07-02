package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.controller.support.RoleGuard;
import com.csc61204.ets.model.AlumniProfileSummary;
import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.LearningPathResult;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.view.AdviceDetailPanel;
import com.csc61204.ets.view.AlumniSkillProfilePanel;
import com.csc61204.ets.view.CourseSelectionPanel;
import com.csc61204.ets.view.EnrollmentResultPanel;
import com.csc61204.ets.view.HomePanel;
import com.csc61204.ets.view.LearningPathPanel;
import com.csc61204.ets.view.LearningPathStrategyPanel;
import com.csc61204.ets.view.MyCoursesPanel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Alumni dashboard, paths, and enrollment screens. */
public final class AlumniNavigationHandler {

    private final NavigationContext ctx;
    private final NavigationRouter router;
    private final Consumer<Course> courseDescriptionAction;

    public AlumniNavigationHandler(
            NavigationContext ctx,
            NavigationRouter router,
            Consumer<Course> courseDescriptionAction
    ) {
        this.ctx = ctx;
        this.router = router;
        this.courseDescriptionAction = courseDescriptionAction;
    }

    public void showHomeScreen() {
        if (ctx.currentUser() == null) {
            router.showLoginScreen();
            return;
        }
        HomePanel homePanel = new HomePanel(
                ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail()),
                totalCoursesByCategory(),
                enrollment -> openEnrollmentDetail(enrollment, router::showHomeScreen)
        );
        homePanel.getCourseSelectionButton().addActionListener(event -> router.showCourseSelectionScreen());
        homePanel.getLearningPathButton().addActionListener(event -> router.showLearningPathStrategyScreen());
        homePanel.getMyCoursesButton().addActionListener(event -> router.showMyCoursesScreen());
        homePanel.getSkillProfileButton().addActionListener(event -> router.showSkillProfileScreen());
        homePanel.getLogoutButton().addActionListener(event -> router.logout());
        ctx.showPanel(homePanel);
    }

    public void showSkillProfileScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.STUDENT)) {
            router.showLoginScreen();
            return;
        }
        List<CourseEnrollment> enrollments = ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail());
        AlumniProfileSummary profileSummary = ctx.skillProfileService.buildProfile(ctx.currentUser(), enrollments);
        AlumniSkillProfilePanel profilePanel = new AlumniSkillProfilePanel(
                profileSummary,
                enrollments,
                fallbackAdvice -> ctx.geminiRagAdviceService.generateAdvice(ctx.currentUser(), enrollments, fallbackAdvice)
        );
        profilePanel.getBackButton().addActionListener(event -> router.showHomeScreen());
        ctx.showPanel(profilePanel);
    }

    public void showCourseSelectionScreen() {
        CourseSelectionPanel selectionPanel = new CourseSelectionPanel(ctx.authService.listSkillDomains());
        selectionPanel.getBackButton().addActionListener(event -> router.showHomeScreen());
        selectionPanel.getBrowseCoursesButton().addActionListener(event -> {
            try {
                if (selectionPanel.getSkillFocus() == null || selectionPanel.getSkillFocus().isBlank()) {
                    ctx.dialogs.warn("Please select a specific skill area.", "Course Selection Error");
                    return;
                }
                LearningPathResult result = ctx.learningPathService.browseCourses(
                        selectionPanel.getSkillDomain(),
                        selectionPanel.getSkillFocus(),
                        ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail())
                );
                router.showCourseBrowseScreen(result);
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Course Selection Error");
            }
        });
        ctx.showPanel(selectionPanel);
    }

    public void showLearningPathStrategyScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.STUDENT)) {
            router.showLoginScreen();
            return;
        }
        LearningPathStrategyPanel strategyPanel = new LearningPathStrategyPanel();
        strategyPanel.getBackButton().addActionListener(event -> router.showHomeScreen());
        strategyPanel.getGenerateRecommendationsButton().addActionListener(event -> {
            try {
                LearningPathResult result = ctx.learningPathService.recommendPersonalizedLearningPath(
                        strategyPanel.getStrategy(),
                        ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail())
                );
                router.showPersonalizedLearningPathScreen(result);
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Learning Path Error");
            }
        });
        ctx.showPanel(strategyPanel);
    }

    public void showLearningPathScreen(LearningPathResult result, Runnable backAction) {
        LearningPathPanel pathPanel = new LearningPathPanel(result);
        pathPanel.getBackButton().addActionListener(event -> backAction.run());
        pathPanel.setCourseDetailsHandler(courseDescriptionAction);
        pathPanel.getEnrollCourseButton().addActionListener(event -> enrollSelectedCourse(pathPanel));
        ctx.showPanel(pathPanel);
    }

    public void showMyCoursesScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.STUDENT)) {
            router.showLoginScreen();
            return;
        }
        MyCoursesPanel myCoursesPanel = new MyCoursesPanel(
                ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail()),
                this::handleCourseCompletion,
                this::showCourseResources,
                router::showEnrollmentDetailScreen
        );
        myCoursesPanel.getBackButton().addActionListener(event -> router.showHomeScreen());
        ctx.showPanel(myCoursesPanel);
    }

    public void showEnrollmentResultScreen(CourseEnrollment enrollment) {
        EnrollmentResultPanel resultPanel = new EnrollmentResultPanel(enrollment);
        resultPanel.getDashboardButton().addActionListener(event -> router.showHomeScreen());
        resultPanel.getProfileButton().addActionListener(event -> router.showSkillProfileScreen());
        resultPanel.getHistoryButton().addActionListener(event -> router.showMyCoursesScreen());
        ctx.showPanel(resultPanel);
    }

    public void showEnrollmentDetailScreen(CourseEnrollment enrollment) {
        openEnrollmentDetail(enrollment, router::showMyCoursesScreen);
    }

    private void enrollSelectedCourse(LearningPathPanel pathPanel) {
        Course selectedCourse = pathPanel.getSelectedCourse();
        if (selectedCourse == null) {
            ctx.dialogs.warn("Please select a course to enroll.", "No Course Selected");
            return;
        }
        try {
            CourseEnrollment enrollment = ctx.learningPathService.registerForCourse(
                    ctx.currentUser().getEmail(),
                    selectedCourse
            );
            ctx.enrollmentRepository.save(enrollment);
            ctx.dialogs.info(
                    "Enrolled in " + selectedCourse.getTitle() + ". Complete it from My Courses when ready.",
                    "Enrollment Successful"
            );
            router.showMyCoursesScreen();
        } catch (IllegalArgumentException exception) {
            ctx.dialogs.error(exception, "Enrollment Error");
        }
    }

    private void showCourseResources(CourseEnrollment enrollment) {
        var courseOptional = ctx.learningPathService.findCourseById(enrollment.getCourseId());
        String skillsTaught = courseOptional.map(Course::getSkillsTaught).orElse("");
        String learningOutcome = courseOptional.map(Course::getLearningOutcome).orElse("");

        List<String> resources = ctx.categoryContentService.buildCourseResourceList(
                enrollment.getCourseTitle(),
                enrollment.getCategory(),
                enrollment.getLevel(),
                skillsTaught,
                learningOutcome
        );

        StringBuilder message = new StringBuilder();
        for (String resource : resources) {
            message.append("• ").append(resource).append("\n");
        }
        ctx.dialogs.info(message.toString(), "Learning Resources — " + enrollment.getCourseTitle());
    }

    private void handleCourseCompletion(CourseEnrollment registeredEnrollment) {
        if (!ctx.dialogs.confirm(
                "Mark \"" + registeredEnrollment.getCourseTitle() + "\" as complete?",
                "Confirm Course Completion"
        )) {
            return;
        }
        try {
            List<CourseEnrollment> history = ctx.enrollmentRepository.findByAlumniEmail(ctx.currentUser().getEmail());
            CourseEnrollment completed = ctx.learningPathService.completeRegisteredEnrollment(
                    registeredEnrollment,
                    history
            );
            ctx.enrollmentRepository.update(completed);
            router.showEnrollmentResultScreen(completed);
        } catch (IllegalArgumentException exception) {
            ctx.dialogs.error(exception, "Completion Error");
        }
    }

    private void openEnrollmentDetail(CourseEnrollment enrollment, Runnable backAction) {
        AdviceDetailPanel detailPanel = new AdviceDetailPanel(enrollment);
        detailPanel.getBackButton().addActionListener(event -> backAction.run());
        ctx.showPanel(detailPanel);
    }

    private Map<String, Integer> totalCoursesByCategory() {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (String category : ctx.authService.listCategoryOptions()) {
            totals.put(category, ctx.learningPathService.listCoursesByCategory(category).size());
        }
        return totals;
    }
}
