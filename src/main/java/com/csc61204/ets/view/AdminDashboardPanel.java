package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseOffering;
import com.csc61204.ets.model.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Admin home with shortcuts to course and lecturer management. */
public class AdminDashboardPanel extends JPanel {

    private final List<JPanel> lecturerCardViews = new ArrayList<>();
    private final List<JPanel> courseCardViews = new ArrayList<>();
    private JButton lecturerManagementButton;
    private JButton courseManagementButton;
    private JButton logoutButton;
    private JButton deleteLecturerButton;
    private JButton deleteCourseButton;
    private JLabel scopeLabel;
    private JPanel lecturerCardsPanel;
    private JPanel courseCardsPanel;
    private String selectedLecturerEmail = "";
    private String selectedCourseSkillFocus = "";

    public AdminDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        logoutButton = UiLayout.compactActionButton("Logout");
        add(UiLayout.pageHeader(
                "Admin Dashboard",
                "Manage lecturers and courses for the lifelong learning catalog.",
                logoutButton
        ), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));

        scopeLabel = UiTheme.mutedLabel("Admin scope: lecturer and course management");
        JPanel summaryRow = new JPanel(new BorderLayout());
        summaryRow.setOpaque(false);
        summaryRow.add(scopeLabel, BorderLayout.WEST);

        JPanel entries = new JPanel(new GridLayout(1, 2, 16, 0));
        entries.setOpaque(false);
        entries.setPreferredSize(new Dimension(0, 100));
        entries.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        EntryActionCard lecturerEntry = EntryActionCard.compact(
                "Lecturer Management",
                "Add a new lecturer account for a skill domain.",
                "Add Lecturer"
        );
        EntryActionCard courseEntry = EntryActionCard.compact(
                "Course Management",
                "Add a new course and assign a lecturer from the same domain.",
                "Add Course"
        );
        lecturerManagementButton = lecturerEntry.actionButton();
        courseManagementButton = courseEntry.actionButton();
        entries.add(lecturerEntry.card());
        entries.add(courseEntry.card());

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        summaryRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        entries.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(summaryRow);
        top.add(Box.createVerticalStrut(14));
        top.add(entries);

        JPanel listsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        listsRow.setOpaque(false);
        listsRow.add(createLecturerListSection());
        listsRow.add(createCourseListSection());

        wrapper.add(top, BorderLayout.NORTH);
        wrapper.add(listsRow, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createLecturerListSection() {
        JPanel section = new JPanel(new BorderLayout(8, 8));
        section.setOpaque(false);

        lecturerCardsPanel = new JPanel();
        lecturerCardsPanel.setLayout(new BoxLayout(lecturerCardsPanel, BoxLayout.Y_AXIS));
        lecturerCardsPanel.setOpaque(false);

        deleteLecturerButton = UiTheme.primaryButton("Delete Selected Lecturer");
        deleteLecturerButton.setPreferredSize(new Dimension(170, 30));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(deleteLecturerButton);

        JScrollPane scrollPane = new JScrollPane(lecturerCardsPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.SOFT_GREY));

        section.add(UiTheme.sectionLabel("Lecturers"), BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private JPanel createCourseListSection() {
        JPanel section = new JPanel(new BorderLayout(8, 8));
        section.setOpaque(false);

        courseCardsPanel = new JPanel();
        courseCardsPanel.setLayout(new BoxLayout(courseCardsPanel, BoxLayout.Y_AXIS));
        courseCardsPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(courseCardsPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.SOFT_GREY));

        deleteCourseButton = UiTheme.primaryButton("Delete Selected Course");
        deleteCourseButton.setPreferredSize(new Dimension(170, 30));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(deleteCourseButton);

        section.add(UiTheme.sectionLabel("Courses"), BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    public void setScopeSummary(String summary) {
        scopeLabel.setText(summary);
    }

    public void setLecturerCards(List<User> lecturers) {
        lecturerCardsPanel.removeAll();
        lecturerCardViews.clear();
        selectedLecturerEmail = "";
        for (User lecturer : lecturers) {
            lecturerCardsPanel.add(Box.createVerticalStrut(6));
            JPanel card = createLecturerCard(lecturer);
            lecturerCardViews.add(card);
            lecturerCardsPanel.add(card);
        }
        lecturerCardsPanel.add(Box.createVerticalGlue());
        lecturerCardsPanel.revalidate();
        lecturerCardsPanel.repaint();
    }

    public void setCourseCards(List<CourseOffering> offerings) {
        courseCardsPanel.removeAll();
        courseCardViews.clear();
        selectedCourseSkillFocus = "";
        for (CourseOffering offering : offerings) {
            courseCardsPanel.add(Box.createVerticalStrut(6));
            JPanel card = createCourseCard(offering);
            courseCardViews.add(card);
            courseCardsPanel.add(card);
        }
        courseCardsPanel.add(Box.createVerticalGlue());
        courseCardsPanel.revalidate();
        courseCardsPanel.repaint();
    }

    private JPanel createLecturerCard(User lecturer) {
        JPanel card = new JPanel(new BorderLayout());
        UiTheme.applyCompactListCardStyle(card);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel title = new JLabel(lecturer.getFullName());
        title.setFont(UiTheme.BODY_FONT.deriveFont(Font.BOLD));
        title.setForeground(UiTheme.TAYLORS_RED);
        JLabel metaLabel = new JLabel(lecturer.getCategory() + "  ·  " + lecturer.getEmail());
        metaLabel.setFont(UiTheme.SMALL_FONT);
        metaLabel.setForeground(UiTheme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(Box.createVerticalStrut(2));
        text.add(metaLabel);
        card.add(text, BorderLayout.CENTER);

        MouseAdapter selectHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                SelectableCardList.highlight(card, lecturerCardViews);
                selectedLecturerEmail = lecturer.getEmail();
            }
        };
        card.addMouseListener(selectHandler);
        text.addMouseListener(selectHandler);
        title.addMouseListener(selectHandler);
        metaLabel.addMouseListener(selectHandler);
        return card;
    }

    private JPanel createCourseCard(CourseOffering offering) {
        JPanel card = new JPanel(new BorderLayout());
        UiTheme.applyCompactListCardStyle(card);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel title = new JLabel(offering.getSkillFocus());
        title.setFont(UiTheme.BODY_FONT.deriveFont(Font.BOLD));
        title.setForeground(UiTheme.TAYLORS_RED);
        String lecturerText = offering.getLecturerName().isBlank()
                ? offering.getLecturerEmail()
                : offering.getLecturerName();
        JLabel metaLabel = new JLabel(offering.getDomain() + "  ·  "
                + (lecturerText.isBlank() ? "Not assigned" : lecturerText));
        metaLabel.setFont(UiTheme.SMALL_FONT);
        metaLabel.setForeground(UiTheme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(Box.createVerticalStrut(2));
        text.add(metaLabel);
        card.add(text, BorderLayout.CENTER);

        MouseAdapter selectHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                SelectableCardList.highlight(card, courseCardViews);
                selectedCourseSkillFocus = offering.getSkillFocus();
            }
        };
        card.addMouseListener(selectHandler);
        text.addMouseListener(selectHandler);
        title.addMouseListener(selectHandler);
        metaLabel.addMouseListener(selectHandler);
        return card;
    }

    public String getSelectedLecturerEmail() {
        return selectedLecturerEmail;
    }

    public String getSelectedCourseSkillFocus() {
        return selectedCourseSkillFocus;
    }

    public JButton getLecturerManagementButton() {
        return lecturerManagementButton;
    }

    public JButton getCourseManagementButton() {
        return courseManagementButton;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }

    public JButton getDeleteLecturerButton() {
        return deleteLecturerButton;
    }

    public JButton getDeleteCourseButton() {
        return deleteCourseButton;
    }
}
