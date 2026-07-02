package com.csc61204.ets.controller.navigation;

import com.csc61204.ets.view.LoginPanel;
import com.csc61204.ets.view.RegisterPanel;

/** Login and alumni registration screens. */
public final class AuthNavigationHandler {

    private final NavigationContext ctx;
    private final NavigationRouter router;

    public AuthNavigationHandler(NavigationContext ctx, NavigationRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    public void showLoginScreen() {
        LoginPanel loginPanel = new LoginPanel();
        loginPanel.getLoginButton().addActionListener(event -> handleLogin(loginPanel));
        loginPanel.getGoRegisterButton().addActionListener(event -> showRegisterScreen());
        ctx.showPanel(loginPanel);
    }

    public void showRegisterScreen() {
        RegisterPanel registerPanel = new RegisterPanel();
        registerPanel.getBackToLoginButton().addActionListener(event -> showLoginScreen());
        registerPanel.getRegisterButton().addActionListener(event -> handleRegistration(registerPanel));
        ctx.showPanel(registerPanel);
    }

    private void handleLogin(LoginPanel loginPanel) {
        ctx.authService.login(loginPanel.getEmail(), loginPanel.getPassword())
                .ifPresentOrElse(user -> {
                    ctx.setCurrentUser(user);
                    switch (user.getRole()) {
                        case ADMIN -> router.showAdminDashboard();
                        case LECTURER -> router.showLecturerDashboard();
                        default -> router.showHomeScreen();
                    }
                }, () -> ctx.dialogs.error("Invalid email or password.", "Login Failed"));
    }

    private void handleRegistration(RegisterPanel registerPanel) {
        try {
            ctx.authService.registerAlumni(
                    registerPanel.getFullName(),
                    registerPanel.getEmail(),
                    registerPanel.getAlumniId(),
                    registerPanel.getPassword(),
                    registerPanel.getConfirmPassword()
            );
            ctx.dialogs.info("Alumni registration successful. You can now login.", "Registration Success");
            showLoginScreen();
        } catch (IllegalArgumentException exception) {
            ctx.dialogs.error(exception, "Registration Error");
        }
    }
}
