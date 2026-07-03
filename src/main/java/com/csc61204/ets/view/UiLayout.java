package com.csc61204.ets.view;

import javax.swing.JButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** Shared layout helpers for page structure and headers. */
public final class UiLayout {

    public static final int PAGE_MARGIN_H = 48;
    public static final int PAGE_MARGIN_V = 36;
    public static final int FORM_MAX_WIDTH = 720;
    public static final int CONTENT_MAX_WIDTH = 960;

    private UiLayout() {
    }

    /** Standard Taylor's red page header with optional action button on the right. */
    public static JPanel pageHeader(String title, String subtitle) {
        return pageHeader(title, subtitle, null);
    }

    public static JPanel pageHeader(String title, String subtitle, JComponent eastAction) {
        JPanel header = new JPanel(new BorderLayout(18, 8));
        header.setBackground(UiTheme.TAYLORS_RED);
        header.setBorder(BorderFactory.createEmptyBorder(22, 32, 22, 32));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(UiTheme.titleLabel(title));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setFont(UiTheme.BODY_FONT);
        textPanel.add(subtitleLabel);

        header.add(new LogoPanel(), BorderLayout.WEST);
        header.add(textPanel, BorderLayout.CENTER);

        if (eastAction != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            right.setOpaque(false);
            right.add(eastAction);
            header.add(right, BorderLayout.EAST);
        }
        return header;
    }

    /** Home dashboard hero with welcome lines and optional logout action. */
    public static JPanel heroHeader(String title, String tagline, String moduleLabel, JComponent eastAction) {
        JPanel header = new JPanel(new BorderLayout(24, 12));
        header.setBackground(UiTheme.TAYLORS_RED);
        header.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel textPanel = new JPanel(new GridLayout(3, 1));
        textPanel.setOpaque(false);
        textPanel.add(UiTheme.titleLabel(title));

        JLabel taglineLabel = new JLabel(tagline);
        taglineLabel.setForeground(Color.WHITE);
        taglineLabel.setFont(UiTheme.BODY_FONT);
        textPanel.add(taglineLabel);

        JLabel moduleLabelView = new JLabel(moduleLabel);
        moduleLabelView.setForeground(new Color(255, 226, 226));
        moduleLabelView.setFont(UiTheme.SMALL_FONT);
        textPanel.add(moduleLabelView);

        header.add(new LogoPanel(), BorderLayout.WEST);
        header.add(textPanel, BorderLayout.CENTER);
        if (eastAction != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            right.setOpaque(false);
            right.add(eastAction);
            header.add(right, BorderLayout.EAST);
        }
        return header;
    }

    /** Compact secondary button for page header actions. */
    public static JButton compactActionButton(String text) {
        JButton button = UiTheme.secondaryButton(text);
        button.setPreferredSize(new Dimension(96, 30));
        button.setFont(UiTheme.SMALL_FONT);
        button.setMargin(new Insets(2, 8, 2, 8));
        return button;
    }

    /** Labelled form field row. */
    public static JPanel labelledField(String labelText, JComponent input) {
        return labelledField(labelText, input, UiTheme.FORM_INPUT_HEIGHT);
    }

    public static JPanel labelledField(String labelText, JComponent input, int inputHeight) {
        JPanel fieldPanel = new JPanel(new BorderLayout(8, 6));
        fieldPanel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.BODY_FONT);
        label.setForeground(UiTheme.TEXT_DARK);
        UiTheme.styleFormInput(input, inputHeight);
        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(input, BorderLayout.CENTER);
        return fieldPanel;
    }

    /** Card shell for editor-style lecturer screens. */
    public static JPanel editorCard(JComponent north, JComponent center, JComponent south) {
        JPanel card = new JPanel(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(card);
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        card.add(north, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        if (south != null) {
            card.add(south, BorderLayout.SOUTH);
        }
        return card;
    }

    public static JPanel pageWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(
                PAGE_MARGIN_V,
                PAGE_MARGIN_H,
                PAGE_MARGIN_V,
                PAGE_MARGIN_H
        ));
        return wrapper;
    }

    public static JPanel centeredForm(JComponent formCard) {
        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);
        formCard.setPreferredSize(new Dimension(FORM_MAX_WIDTH, formCard.getPreferredSize().height));
        formCard.setMaximumSize(new Dimension(FORM_MAX_WIDTH, Integer.MAX_VALUE));
        center.add(formCard);
        return center;
    }

    public static JPanel centeredContent(JComponent content) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 0, 0);
        content.setMaximumSize(new Dimension(CONTENT_MAX_WIDTH, Integer.MAX_VALUE));
        panel.add(content, constraints);
        return panel;
    }
}
