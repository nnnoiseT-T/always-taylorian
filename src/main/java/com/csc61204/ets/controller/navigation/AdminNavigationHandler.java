package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.controller.support.RoleGuard;
import com.csc61204.ets.model.CourseOffering;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.view.AdminCourseManagementPanel;
import com.csc61204.ets.view.AdminDashboardPanel;
import com.csc61204.ets.view.AdminLecturerManagementPanel;

import java.util.List;

/** Admin dashboard and catalog management screens. */
public final class AdminNavigationHandler {

    private final NavigationContext ctx;
    private final NavigationRouter router;

    public AdminNavigationHandler(NavigationContext ctx, NavigationRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    public void showAdminDashboard() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.ADMIN)) {
            router.showLoginScreen();
            return;
        }
        AdminDashboardPanel adminPanel = new AdminDashboardPanel();
        refreshHomeData(adminPanel);

        adminPanel.getLecturerManagementButton().addActionListener(event -> showLecturerManagementScreen());
        adminPanel.getCourseManagementButton().addActionListener(event -> showCourseManagementScreen());
        adminPanel.getDeleteLecturerButton().addActionListener(event -> deleteSelectedLecturer(adminPanel));
        adminPanel.getDeleteCourseButton().addActionListener(event -> deleteSelectedCourse(adminPanel));
        adminPanel.getLogoutButton().addActionListener(event -> router.logout());
        ctx.showPanel(adminPanel);
    }

    private void showLecturerManagementScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.ADMIN)) {
            router.showLoginScreen();
            return;
        }
        AdminLecturerManagementPanel panel = new AdminLecturerManagementPanel();
        panel.setDomainOptions(ctx.authService.listSkillDomains());
        panel.getBackButton().addActionListener(event -> showAdminDashboard());
        panel.getAddLecturerButton().addActionListener(event -> {
            try {
                ctx.authService.createLecturerAccount(
                        panel.getLecturerName(),
                        panel.getLecturerEmail(),
                        panel.getSelectedLecturerDomain(),
                        panel.getLecturerPassword()
                );
                panel.clearLecturerForm();
                ctx.dialogs.info("Lecturer account added successfully.", "Success");
                showAdminDashboard();
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Add Lecturer Error");
            }
        });
        ctx.showPanel(panel);
    }

    private void showCourseManagementScreen() {
        if (!RoleGuard.hasRole(ctx.currentUser(), UserRole.ADMIN)) {
            router.showLoginScreen();
            return;
        }
        AdminCourseManagementPanel panel = new AdminCourseManagementPanel();
        panel.setDomainOptions(ctx.authService.listSkillDomains());
        String courseDomain = panel.getSelectedCourseDomain();
        if (courseDomain.isBlank() && !ctx.authService.listSkillDomains().isEmpty()) {
            courseDomain = ctx.authService.listSkillDomains().get(0);
        }
        panel.setCourseLecturerOptions(ctx.adminCatalogService.listLecturersByDomain(courseDomain));

        panel.getBackButton().addActionListener(event -> showAdminDashboard());
        panel.getAddCourseButton().addActionListener(event -> {
            try {
                ctx.adminCatalogService.createCourseOffering(
                        panel.getSelectedCourseDomain(),
                        panel.getCourseName(),
                        panel.getSelectedCourseLecturerEmail()
                );
                panel.clearCourseForm();
                ctx.dialogs.info("Course added and assigned successfully.", "Success");
                showAdminDashboard();
            } catch (IllegalArgumentException exception) {
                ctx.dialogs.error(exception, "Add Course Error");
            }
        });
        panel.getCourseDomainComboBox().addActionListener(event -> {
            String domain = panel.getSelectedCourseDomain();
            panel.setCourseLecturerOptions(ctx.adminCatalogService.listLecturersByDomain(domain));
        });
        ctx.showPanel(panel);
    }

    private void deleteSelectedLecturer(AdminDashboardPanel adminPanel) {
        if (adminPanel.getSelectedLecturerEmail().isBlank()) {
            ctx.dialogs.warn("Please click a lecturer card to select one first.", "Delete Lecturer Error");
            return;
        }
        try {
            ctx.authService.deleteLecturerAccount(adminPanel.getSelectedLecturerEmail(), ctx.currentUser().getEmail());
            refreshHomeData(adminPanel);
            ctx.dialogs.info("Lecturer account deleted.", "Success");
        } catch (IllegalArgumentException exception) {
            ctx.dialogs.error(exception, "Delete Lecturer Error");
        }
    }

    private void deleteSelectedCourse(AdminDashboardPanel adminPanel) {
        if (adminPanel.getSelectedCourseSkillFocus().isBlank()) {
            ctx.dialogs.warn("Please click a course card to select one first.", "Delete Course Error");
            return;
        }
        try {
            ctx.adminCatalogService.deleteCourseOffering(adminPanel.getSelectedCourseSkillFocus());
            refreshHomeData(adminPanel);
            ctx.dialogs.info("Course deleted successfully.", "Success");
        } catch (IllegalArgumentException exception) {
            ctx.dialogs.error(exception, "Delete Course Error");
        }
    }

    private void refreshHomeData(AdminDashboardPanel adminPanel) {
        int registeredAlumni = ctx.authService.countRegisteredAlumni();
        List<User> lecturers = ctx.authService.listLecturerAccounts();
        List<CourseOffering> offerings = ctx.adminCatalogService.listCourseOfferings();
        adminPanel.setScopeSummary(
                "Lecturers: " + lecturers.size()
                        + " | Courses: " + offerings.size()
                        + " | Registered alumni: " + registeredAlumni
        );
        adminPanel.setLecturerCards(lecturers);
        adminPanel.setCourseCards(offerings);
    }
}
