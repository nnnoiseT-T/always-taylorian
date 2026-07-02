package com.csc61204.ets.controller.support;

import javax.swing.JOptionPane;
import java.awt.Component;


/** Centralised JOptionPane helpers for consistent user feedback. */

public final class UserDialogs {

    private final Component parent;

    public UserDialogs(Component parent) {
        this.parent = parent;
    }

    public void info(String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public void warn(String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public void error(String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public void error(IllegalArgumentException exception, String title) {
        error(exception.getMessage(), title);
    }

    public boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
