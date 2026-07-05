package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** Lists active and completed enrollments for the signed-in alumni. */
public class MyCoursesPanel extends JPanel {

    private static final String VIEW_ACTIVE = "active";
    private static final String VIEW_COMPLETED = "completed";

    private final List<CourseEnrollment> allEnrollments;
    private final Consumer<CourseEnrollment> onMarkComplete;
    private final Consumer<CourseEnrollment> onViewResources;
    private final Consumer<CourseEnrollment> onViewDetails;
    private final JButton backButton;
    private final JComboBox<ViewOption> viewSelector;
    private final JLabel sectionTitleLabel;
    private final JLabel sectionHintLabel;
    private final JPanel rowsPanel;

    public MyCoursesPanel(
            List<CourseEnrollment> allEnrollments,
            Consumer<CourseEnrollment> onMarkComplete,
            Consumer<CourseEnrollment> onViewResources,
            Consumer<CourseEnrollment> onViewDetails
    ) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        this.allEnrollments = List.copyOf(allEnrollments);
        this.onMarkComplete = onMarkComplete;
        this.onViewResources = onViewResources;
        this.onViewDetails = onViewDetails;
        backButton = UiTheme.secondaryButton("Back to Dashboard");
        viewSelector = new JComboBox<>();
        UiTheme.styleComboBox(viewSelector, 34);
        sectionTitleLabel = UiTheme.sectionLabel("Active Enrollments");
        sectionHintLabel = UiTheme.mutedLabel("Courses you are currently taking.");
        rowsPanel = new JPanel();
        rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));
        rowsPanel.setOpaque(false);

        viewSelector.addActionListener(event -> renderCurrentView());

        add(UiLayout.pageHeader(
                "My Courses",
                "Switch between active and completed courses using the view filter below.",
                backButton
        ), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        refreshViewSelectorOptions();
        renderCurrentView();
    }

    private JPanel createContentPanel() {
        JPanel wrapper = UiLayout.pageWrapper();
        wrapper.setLayout(new BorderLayout(0, 20));

        JPanel toolbarCard = new JPanel(new BorderLayout(16, 12));
        UiTheme.applyCardStyle(toolbarCard);
        toolbarCard.add(UiTheme.sectionLabel("Course View"), BorderLayout.NORTH);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterRow.setOpaque(false);
        JLabel filterLabel = new JLabel("Show:");
        filterLabel.setFont(UiTheme.BODY_FONT);
        filterLabel.setForeground(UiTheme.TEXT_DARK);
        viewSelector.setPreferredSize(new Dimension(280, 34));
        filterRow.add(filterLabel);
        filterRow.add(viewSelector);
        toolbarCard.add(filterRow, BorderLayout.CENTER);

        JPanel listCard = new JPanel(new BorderLayout(0, 14));
        UiTheme.applyCardStyle(listCard);

        JPanel listHeader = new JPanel();
        listHeader.setLayout(new BoxLayout(listHeader, BoxLayout.Y_AXIS));
        listHeader.setOpaque(false);
        sectionTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionHintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        listHeader.add(sectionTitleLabel);
        listHeader.add(Box.createVerticalStrut(4));
        listHeader.add(sectionHintLabel);
        listCard.add(listHeader, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(rowsPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.SOFT_GREY));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setMinimumSize(new Dimension(520, 320));
        listCard.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(toolbarCard, BorderLayout.NORTH);
        wrapper.add(listCard, BorderLayout.CENTER);
        return wrapper;
    }

    private void refreshViewSelectorOptions() {
        String selectedKey = selectedViewKey();
        int activeCount = countByStatus(EnrollmentStatus.REGISTERED);
        int completedCount = countByStatus(EnrollmentStatus.COMPLETED);

        viewSelector.removeAllItems();
        viewSelector.addItem(new ViewOption(VIEW_ACTIVE, "Active Enrollments (" + activeCount + ")"));
        viewSelector.addItem(new ViewOption(VIEW_COMPLETED, "Completed Courses (" + completedCount + ")"));

        for (int index = 0; index < viewSelector.getItemCount(); index++) {
            ViewOption option = viewSelector.getItemAt(index);
            if (option.key().equals(selectedKey)) {
                viewSelector.setSelectedIndex(index);
                return;
            }
        }
        viewSelector.setSelectedIndex(0);
    }

    private void renderCurrentView() {
        boolean showingActive = VIEW_ACTIVE.equals(selectedViewKey());
        rowsPanel.removeAll();

        List<CourseEnrollment> enrollments = allEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == (showingActive
                        ? EnrollmentStatus.REGISTERED
                        : EnrollmentStatus.COMPLETED))
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt).reversed())
                .toList();

        if (showingActive) {
            sectionTitleLabel.setText("Active Enrollments");
            sectionHintLabel.setText("Open resources or mark a course complete when you finish the module.");
        } else {
            sectionTitleLabel.setText("Completed Courses");
            sectionHintLabel.setText("Review milestone details for courses you have already finished.");
        }

        if (enrollments.isEmpty()) {
            rowsPanel.add(EnrollmentRows.emptyCard(showingActive
                    ? "No active enrollments. Browse courses or open Learning Path to enroll."
                    : "No completed courses yet. Mark a course complete to unlock medals."));
        } else {
            for (CourseEnrollment enrollment : enrollments) {
                rowsPanel.add(EnrollmentRows.actionRow(
                        enrollment,
                        showingActive,
                        onViewResources,
                        onMarkComplete,
                        onViewDetails
                ));
                rowsPanel.add(Box.createVerticalStrut(14));
            }
        }

        rowsPanel.revalidate();
        rowsPanel.repaint();
    }

    private int countByStatus(EnrollmentStatus status) {
        return (int) allEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == status)
                .count();
    }

    private String selectedViewKey() {
        ViewOption selected = (ViewOption) viewSelector.getSelectedItem();
        return selected == null ? VIEW_ACTIVE : selected.key();
    }

    public JButton getBackButton() {
        return backButton;
    }

    private record ViewOption(String key, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
