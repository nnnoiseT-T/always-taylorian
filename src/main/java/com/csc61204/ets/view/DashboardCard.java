package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Dashboard card. */
public class DashboardCard extends JPanel {

    private final JButton actionButton;

    public DashboardCard(String title, String description, String actionText) {
        setLayout(new BorderLayout(12, 12));
        UiTheme.applyCardStyle(this);
        setPreferredSize(new Dimension(0, 200));
        setMinimumSize(new Dimension(200, 180));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        titleLabel.setForeground(UiTheme.TEXT_DARK);

        JLabel descriptionLabel = new JLabel(
                "<html><div style='width:280px;text-align:center;line-height:1.45;'>"
                        + description
                        + "</div></html>",
                JLabel.CENTER
        );
        descriptionLabel.setAlignmentX(CENTER_ALIGNMENT);
        descriptionLabel.setFont(UiTheme.SMALL_FONT);
        descriptionLabel.setForeground(UiTheme.TEXT_MUTED);

        actionButton = UiTheme.primaryButton(actionText);
        actionButton.setPreferredSize(new Dimension(180, 38));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        textPanel.add(Box.createVerticalGlue());
        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        textPanel.add(descriptionLabel);
        textPanel.add(Box.createVerticalGlue());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(actionButton);

        add(textPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    public JButton getActionButton() {
        return actionButton;
    }
}
