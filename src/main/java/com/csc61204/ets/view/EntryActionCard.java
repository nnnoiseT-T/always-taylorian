package com.csc61204.ets.view;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** Dashboard entry card with title, description, and primary action button. */
public final class EntryActionCard {

    private final JPanel card;
    private final JButton actionButton;

    private EntryActionCard(JPanel card, JButton actionButton) {
        this.card = card;
        this.actionButton = actionButton;
    }

    /** Compact horizontal card used on the admin dashboard. */
    public static EntryActionCard compact(String title, String description, String buttonText) {
        return compact(title, description, buttonText, 280);
    }

    public static EntryActionCard compact(String title, String description, String buttonText, int descriptionWidth) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        UiTheme.applyCompactCardStyle(card);
        card.setPreferredSize(new Dimension(0, 100));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(titleLabel(title, UiTheme.BODY_FONT.deriveFont(Font.BOLD, 15f)));
        text.add(Box.createVerticalStrut(4));
        text.add(descriptionLabel(description, descriptionWidth, UiTheme.SMALL_FONT));

        JButton button = UiTheme.primaryButton(buttonText);
        button.setPreferredSize(new Dimension(128, 32));
        button.setFont(UiTheme.SMALL_FONT);

        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        action.setOpaque(false);
        action.add(button);

        card.add(text, BorderLayout.CENTER);
        card.add(action, BorderLayout.EAST);
        return new EntryActionCard(card, button);
    }

    /** Standard card with action button below the text (lecturer dashboard). */
    public static EntryActionCard standard(String title, String description, String buttonText) {
        return standard(title, description, buttonText, 360);
    }

    public static EntryActionCard standard(String title, String description, String buttonText, int descriptionWidth) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        UiTheme.applyCardStyle(card);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 8));
        text.setOpaque(false);
        text.add(titleLabel(title, UiTheme.SECTION_FONT));
        text.add(descriptionLabel(description, descriptionWidth, UiTheme.BODY_FONT));

        JButton button = UiTheme.primaryButton(buttonText);
        button.setPreferredSize(new Dimension(150, 36));

        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        action.setOpaque(false);
        action.add(button);

        card.add(text, BorderLayout.CENTER);
        card.add(action, BorderLayout.SOUTH);
        return new EntryActionCard(card, button);
    }

    public JPanel card() {
        return card;
    }

    public JButton actionButton() {
        return actionButton;
    }

    private static JLabel titleLabel(String title, Font font) {
        JLabel label = new JLabel(title);
        label.setFont(font);
        label.setForeground(UiTheme.TEXT_DARK);
        return label;
    }

    private static JLabel descriptionLabel(String description, int width, Font font) {
        JLabel label = new JLabel("<html><div style='width:" + width + "px;'>" + description + "</div></html>");
        label.setFont(font);
        label.setForeground(UiTheme.TEXT_MUTED);
        return label;
    }
}
