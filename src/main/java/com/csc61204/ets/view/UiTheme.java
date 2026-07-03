package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Application colour palette and Swing styling helpers. */
public final class UiTheme {

    public static final Color TAYLORS_RED = new Color(198, 18, 31);
    public static final Color PORTAL_BLUE = new Color(21, 101, 192);
    public static final Color DARK_RED = new Color(154, 12, 24);
    public static final Color BACKGROUND = new Color(247, 247, 247);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color SOFT_GREY = new Color(232, 232, 232);
    public static final Color TEXT_DARK = new Color(35, 35, 35);
    public static final Color TEXT_MUTED = new Color(105, 105, 105);
    public static final Color INPUT_BORDER = new Color(195, 195, 195);

    public static final int FORM_INPUT_HEIGHT = 34;

    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 30);
    public static final Font SECTION_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private UiTheme() {
    }

    public static JLabel titleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(Color.WHITE);
        return label;
    }

    public static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static JLabel valueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TAYLORS_RED);
        return label;
    }

    public static JLabel metricLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT.deriveFont(Font.BOLD));
        label.setForeground(TAYLORS_RED);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_GREY),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return label;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(TAYLORS_RED);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PORTAL_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void applyCardStyle(JComponent component) {
        component.setBackground(CARD_BACKGROUND);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_GREY),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));
    }

    public static void applyListCardStyle(JComponent component) {
        component.setBackground(CARD_BACKGROUND);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_GREY),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
    }

    public static void applyCompactCardStyle(JComponent component) {
        component.setBackground(CARD_BACKGROUND);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_GREY),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
    }

    public static void applyCompactListCardStyle(JComponent component) {
        component.setBackground(CARD_BACKGROUND);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_GREY),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        styleComboBox(comboBox, FORM_INPUT_HEIGHT);
    }

    public static void styleComboBox(JComboBox<?> comboBox, int preferredHeight) {
        comboBox.setOpaque(false);
        comboBox.setBackground(CARD_BACKGROUND);
        comboBox.setBorder(null);
        comboBox.setPreferredSize(new Dimension(0, preferredHeight));
    }

    public static void styleTextInput(JComponent component) {
        styleTextInput(component, FORM_INPUT_HEIGHT);
    }

    public static void styleTextInput(JComponent component, int preferredHeight) {
        component.setOpaque(true);
        component.setBackground(Color.WHITE);
        component.setBorder(BorderFactory.createLineBorder(INPUT_BORDER));
        component.setPreferredSize(new Dimension(0, preferredHeight));
    }

    public static void styleFormInput(JComponent component) {
        styleFormInput(component, FORM_INPUT_HEIGHT);
    }

    public static void styleFormInput(JComponent component, int preferredHeight) {
        if (component instanceof JComboBox<?> comboBox) {
            styleComboBox(comboBox, preferredHeight);
            return;
        }
        if (component instanceof JScrollPane scrollPane) {
            scrollPane.setOpaque(true);
            scrollPane.setBackground(Color.WHITE);
            scrollPane.setBorder(BorderFactory.createLineBorder(INPUT_BORDER));
            scrollPane.setPreferredSize(new Dimension(0, Math.max(preferredHeight, 100)));
            return;
        }
        styleTextInput(component, preferredHeight);
    }
}
