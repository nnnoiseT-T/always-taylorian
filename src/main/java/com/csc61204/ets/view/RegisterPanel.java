package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Register screen. */
public class RegisterPanel extends JPanel {

    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField alumniIdField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backToLoginButton;

    public RegisterPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        add(UiLayout.pageHeader(
                "Alumni Registration",
                "Register as a Taylor's University graduate to access lifelong learning."
        ), BorderLayout.NORTH);
        add(createFormCard(), BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(36, 240, 36, 240));

        JPanel formCard = new JPanel(new GridLayout(7, 1, 10, 10));
        UiTheme.applyCardStyle(formCard);

        formCard.add(UiTheme.sectionLabel("Create Alumni Account"));

        fullNameField = new JTextField();
        emailField = new JTextField();
        alumniIdField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        formCard.add(UiLayout.labelledField("Full Name", fullNameField));
        formCard.add(UiLayout.labelledField("Email", emailField));
        formCard.add(UiLayout.labelledField("Alumni ID", alumniIdField));
        formCard.add(UiLayout.labelledField("Password", passwordField));
        formCard.add(UiLayout.labelledField("Confirm Password", confirmPasswordField));

        registerButton = UiTheme.primaryButton("Register");
        backToLoginButton = UiTheme.secondaryButton("Back to Login");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(backToLoginButton);
        actionPanel.add(registerButton);
        formCard.add(actionPanel);

        wrapper.add(formCard, BorderLayout.NORTH);
        return wrapper;
    }

    public String getFullName() {
        return fullNameField.getText().trim();
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    public String getAlumniId() {
        return alumniIdField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public String getConfirmPassword() {
        return new String(confirmPasswordField.getPassword());
    }

    public JButton getRegisterButton() {
        return registerButton;
    }

    public JButton getBackToLoginButton() {
        return backToLoginButton;
    }
}
