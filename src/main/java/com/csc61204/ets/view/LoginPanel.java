package com.csc61204.ets.view;

import com.csc61204.ets.AppBranding;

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
import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.KeyStroke;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.JTextComponent;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/** Alumni login form. */
public class LoginPanel extends JPanel {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton goRegisterButton;

    public LoginPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        add(UiLayout.pageHeader(
                AppBranding.APP_NAME,
                "Login with alumni, lecturer, or admin account"
        ), BorderLayout.NORTH);
        add(createFormCard(), BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(46, 280, 46, 280));

        JPanel formCard = new JPanel(new GridLayout(4, 1, 10, 10));
        UiTheme.applyCardStyle(formCard);

        formCard.add(UiTheme.sectionLabel("Login"));

        emailField = new JTextField();
        passwordField = new JPasswordField();
        enableClipboardShortcuts(emailField);
        enableClipboardShortcuts(passwordField);
        formCard.add(UiLayout.labelledField("Email", emailField));
        formCard.add(UiLayout.labelledField("Password", passwordField));

        loginButton = UiTheme.primaryButton("Login");
        goRegisterButton = UiTheme.secondaryButton("Alumni Register");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(goRegisterButton);
        actionPanel.add(loginButton);
        formCard.add(actionPanel);

        wrapper.add(formCard, BorderLayout.NORTH);
        return wrapper;
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JButton getGoRegisterButton() {
        return goRegisterButton;
    }

    private void enableClipboardShortcuts(JTextComponent component) {
        component.setDragEnabled(true);

        InputMap inputMap = component.getInputMap();
        ActionMap actionMap = component.getActionMap();
        bindClipboardAction(inputMap, actionMap, "copy", DefaultEditorKit.copyAction, KeyEvent.VK_C);
        bindClipboardAction(inputMap, actionMap, "paste", DefaultEditorKit.pasteAction, KeyEvent.VK_V);
        bindClipboardAction(inputMap, actionMap, "cut", DefaultEditorKit.cutAction, KeyEvent.VK_X);

        actionMap.put("paste-clipboard", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                pasteFromSystemClipboard(component);
            }
        });
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_V, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), "paste-clipboard");
    }

    private void bindClipboardAction(
            InputMap inputMap,
            ActionMap actionMap,
            String actionName,
            String editorKitAction,
            int keyCode
    ) {
        Action action = actionMap.get(editorKitAction);
        if (action == null) {
            return;
        }
        actionMap.put(actionName, action);
        inputMap.put(KeyStroke.getKeyStroke(keyCode, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), actionName);
        inputMap.put(KeyStroke.getKeyStroke(keyCode, KeyEvent.CTRL_DOWN_MASK), actionName);
    }

    private void pasteFromSystemClipboard(JTextComponent component) {
        try {
            Object content = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            if (content == null) {
                return;
            }
            String text = content.toString().trim();
            if (text.isEmpty()) {
                return;
            }
            component.replaceSelection(text);
        } catch (Exception ignored) {
            Action pasteAction = component.getActionMap().get(DefaultEditorKit.pasteAction);
            if (pasteAction != null) {
                pasteAction.actionPerformed(new ActionEvent(component, ActionEvent.ACTION_PERFORMED, "paste"));
            }
        }
    }
}
