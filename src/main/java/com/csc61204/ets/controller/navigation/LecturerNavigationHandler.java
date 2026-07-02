package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.controller.support.RoleGuard;
import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.view.CourseDescriptionDialog;
import com.csc61204.ets.view.LecturerCourseCatalogPanel;
import com.csc61204.ets.view.LecturerCourseMaterialsPanel;
import com.csc61204.ets.view.LecturerDashboardPanel;
import com.csc61204.ets.view.LecturerStudentDataPanel;

import java.util.List;

/** Lecturer dashboard and course content screens. */
public final class LecturerNavigationHandler {

    private final NavigationContext ctx;
    private final NavigationRouter router;

    public LecturerNavigationHandler(NavigationContext ctx, NavigationRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    public void showLecturerDashboard() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.LECTURER)) {
            router.showLoginScreen();
            return;
        }
        ctx.categoryContentService.ensureCategoryScope(resolveSkillFocus());
        LecturerDashboardPanel lecturerPanel = new LecturerDashboardPanel();
        refreshDashboardData(lecturerPanel);

        lecturerPanel.getAssignedCourseComboBox().addActionListener(event -> {
            ctx.setLecturerSkillFocus(lecturerPanel.getSelectedAssignedCourse());
            refreshDashboardData(lecturerPanel);
        });
        lecturerPanel.getCourseCatalogEntryButton().addActionListener(event -> showCourseCatalogScreen());
        lecturerPanel.getLearningMaterialsEntryButton().addActionListener(event -> showCourseMaterialsScreen());
        lecturerPanel.getStudentDataEntryButton().addActionListener(event -> showStudentDataScreen());
        lecturerPanel.getRefreshButton().addActionListener(event -> refreshDashboardData(lecturerPanel));
        lecturerPanel.getLogoutButton().addActionListener(event -> router.logout());
        ctx.showPanel(lecturerPanel);
    }

    public void showCourseDescription(Course course) {
        String lecturerName = ctx.adminCatalogService.findLecturerNameForSkillFocus(course.getCategory())
                .orElseGet(() -> ctx.authService.listLecturerAccountsByDomain(course.getDomain()).stream()
                        .findFirst()
                        .map(User::getFullName)
                        .orElse("Not assigned"));
        CourseDescriptionDialog.show(ctx.mainFrame, course, lecturerName);
    }

    private void showCourseCatalogScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.LECTURER)) {
            router.showLoginScreen();
            return;
        }
        LecturerCourseCatalogPanel catalogPanel = new LecturerCourseCatalogPanel(resolveSkillFocus());
        refreshCatalogData(catalogPanel);
        catalogPanel.getBackButton().addActionListener(event -> showLecturerDashboard());
        catalogPanel.getLevelComboBox().addActionListener(event -> refreshCatalogData(catalogPanel));
        catalogPanel.getSaveButton().addActionListener(event -> {
            try {
                ctx.learningPathService.updateCourseDescription(
                        resolveSkillFocus(),
                        catalogPanel.getSelectedLevel(),
                        catalogPanel.getDescriptionText()
                );
                refreshCatalogData(catalogPanel);
                ctx.dialogs.info(catalogPanel.getSelectedLevel().displayName() + " course description saved.", "Success");
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Course Description Error");
            }
        });
        ctx.showPanel(catalogPanel);
    }

    private void showCourseMaterialsScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.LECTURER)) {
            router.showLoginScreen();
            return;
        }
        LecturerCourseMaterialsPanel materialsPanel = new LecturerCourseMaterialsPanel(resolveSkillFocus());
        refreshMaterialsData(materialsPanel);
        materialsPanel.getBackButton().addActionListener(event -> showLecturerDashboard());
        materialsPanel.getLevelComboBox().addActionListener(event -> refreshMaterialsData(materialsPanel));
        materialsPanel.getSaveButton().addActionListener(event -> {
            try {
                ctx.categoryContentService.saveLearningMaterials(
                        resolveSkillFocus(),
                        materialsPanel.getSelectedLevel(),
                        materialsPanel.getMaterialsText()
                );
                ctx.dialogs.info(materialsPanel.getSelectedLevel().displayName() + " materials saved.", "Success");
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Learning Materials Error");
            }
        });
        ctx.showPanel(materialsPanel);
    }

    private void showStudentDataScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.LECTURER)) {
            router.showLoginScreen();
            return;
        }
        LecturerStudentDataPanel studentDataPanel = new LecturerStudentDataPanel(resolveSkillFocus());
        studentDataPanel.setEnrollmentData(ctx.enrollmentRepository.findByCategory(resolveSkillFocus()));
        studentDataPanel.getBackButton().addActionListener(event -> showLecturerDashboard());
        ctx.showPanel(studentDataPanel);
    }

    private void refreshDashboardData(LecturerDashboardPanel lecturerPanel) {
        String skillFocus = resolveSkillFocus();
        List<String> assignedCourses = ctx.adminCatalogService.listAssignedSkillFocuses(ctx.currentUser().getEmail());
        if (assignedCourses.isEmpty()) {
            assignedCourses = List.of(skillFocus);
        }
        int registeredAlumni = ctx.authService.countRegisteredAlumni();
        lecturerPanel.setRegisteredAlumniSummary(
                "Registered alumni: " + registeredAlumni + " (alumni appear below after enrolling in this course)"
        );
        lecturerPanel.setAssignedCourseOptions(assignedCourses, skillFocus);
        lecturerPanel.setCategoryContentScopeSummary("Assigned course: " + skillFocus);
        lecturerPanel.setAlumniEnrollments(ctx.enrollmentRepository.findByCategory(skillFocus));
    }

    private void refreshCatalogData(LecturerCourseCatalogPanel catalogPanel) {
        CourseLevel level = catalogPanel.getSelectedLevel();
        var course = ctx.learningPathService.findCourseByCategoryAndLevel(resolveSkillFocus(), level);
        catalogPanel.setLinkedCourse(course, ctx.currentUser().getFullName());
        catalogPanel.setDescriptionText(course.map(Course::getDescription).orElse(""));
    }

    private void refreshMaterialsData(LecturerCourseMaterialsPanel materialsPanel) {
        CourseLevel level = materialsPanel.getSelectedLevel();
        materialsPanel.setLinkedCourse(ctx.learningPathService.findCourseByCategoryAndLevel(resolveSkillFocus(), level));
        materialsPanel.setMaterialsText(ctx.categoryContentService.getLearningMaterials(resolveSkillFocus(), level));
    }

    private String resolveSkillFocus() {
        List<String> assignedCourses = ctx.adminCatalogService.listAssignedSkillFocuses(ctx.currentUser().getEmail());
        if (!assignedCourses.isEmpty()) {
            String focus = ctx.lecturerSkillFocus();
            if (focus != null && assignedCourses.stream().anyMatch(course -> course.equalsIgnoreCase(focus))) {
                return focus;
            }
            ctx.setLecturerSkillFocus(assignedCourses.get(0));
            return ctx.lecturerSkillFocus();
        }
        return ctx.currentUser().getCategory();
    }
}
