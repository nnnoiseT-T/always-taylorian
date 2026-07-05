package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Strategy picker for Next Step, Explore New, or Skill Balance recommendations. */
public class LearningPathStrategyPanel extends JPanel {

    private final JComboBox<String> strategyComboBox;
    private final JButton generateRecommendationsButton;
    private final JButton backButton;

    public LearningPathStrategyPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        strategyComboBox = new JComboBox<>(new String[]{"Next Step", "Skill Balance", "Explore New"});
        UiTheme.styleComboBox(strategyComboBox);
        generateRecommendationsButton = UiTheme.primaryButton("Get Recommendations");
        backButton = UiTheme.secondaryButton("Back to Dashboard");

        add(UiLayout.pageHeader(
                "Learning Path",
                "Choose how Always Taylorian should recommend your next courses based on your history."
        ), BorderLayout.NORTH);
        add(createFormCard(), BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        UiTheme.applyCardStyle(formCard);

        formCard.add(UiTheme.sectionLabel("Recommendation Strategy"));
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(UiLayout.labelledField("Strategy", strategyComboBox));
        formCard.add(Box.createVerticalStrut(18));
        formCard.add(UiTheme.mutedLabel(
                "Next Step — for each skill area you already studied, recommend the next difficulty level."
        ));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(UiTheme.mutedLabel(
                "Skill Balance — in your most active domain, recommend every course at the lowest incomplete level (all beginners, then all intermediates, then all advanced)."
        ));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(UiTheme.mutedLabel(
                "Explore New — every beginner course in each skill domain you have not completed yet."
        ));
        formCard.add(Box.createVerticalStrut(22));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.add(backButton);
        actionPanel.add(generateRecommendationsButton);
        formCard.add(actionPanel);

        JPanel wrapperPanel = UiLayout.pageWrapper();
        wrapperPanel.add(UiLayout.centeredForm(formCard), BorderLayout.CENTER);
        return wrapperPanel;
    }

    public String getStrategy() {
        return (String) strategyComboBox.getSelectedItem();
    }

    public JButton getGenerateRecommendationsButton() {
        return generateRecommendationsButton;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
