package com.csc61204.ets.view;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputAdapter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/** Reusable enrollment list rows for dashboard views. */
public final class EnrollmentRows {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private EnrollmentRows() {
    }

    public static JPanel emptyCard(String message) {
        JPanel emptyCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        UiTheme.applyListCardStyle(emptyCard);
        emptyCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        JLabel emptyLabel = new JLabel(message);
        emptyLabel.setFont(UiTheme.BODY_FONT);
        emptyLabel.setForeground(UiTheme.TEXT_MUTED);
        emptyCard.add(emptyLabel);
        return emptyCard;
    }

    /** Compact clickable row used on the alumni home dashboard. */
    public static JPanel compactClickable(CourseEnrollment enrollment, Consumer<CourseEnrollment> onClick) {
        JPanel row = baseRow();
        row.setPreferredSize(new Dimension(Integer.MAX_VALUE, 88));
        row.setMinimumSize(new Dimension(0, 80));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JLabel titleLabel = styledTitle(enrollment.getCourseTitle(), false);
        JLabel focusLabel = metaLabel(enrollment.getCategory());
        JLabel metaLabel = metaLabel(
                enrollment.getEnrolledAt().format(DATE) + "   ·   " + statusLabel(enrollment.getStatus())
        );
        metaLabel.setForeground(UiTheme.TEXT_DARK);

        row.add(titleLabel);
        row.add(Box.createVerticalStrut(6));
        row.add(focusLabel);
        row.add(Box.createVerticalStrut(4));
        row.add(metaLabel);

        if (onClick != null) {
            installHoverClick(row, enrollment, onClick, titleLabel, focusLabel, metaLabel);
        }
        return row;
    }

    /** Action row with resources and complete/details buttons. */
    public static JPanel actionRow(
            CourseEnrollment enrollment,
            boolean activeSection,
            Consumer<CourseEnrollment> onResources,
            Consumer<CourseEnrollment> onComplete,
            Consumer<CourseEnrollment> onDetails
    ) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        UiTheme.applyListCardStyle(row);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JLabel titleLabel = styledTitle(enrollment.getCourseTitle(), true);
        JLabel metaLabel = metaLabel(enrollment.getCategory()
                + "  •  " + enrollment.getLevel()
                + "  •  Enrolled " + enrollment.getEnrolledAt().format(DATE));
        JLabel statusLabel = new JLabel("<html>" + enrollment.getMilestoneMessage() + "</html>");
        statusLabel.setFont(UiTheme.BODY_FONT);
        statusLabel.setForeground(UiTheme.TEXT_DARK);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton resourcesButton = UiTheme.secondaryButton("Resources");
        resourcesButton.setPreferredSize(new Dimension(118, 36));
        resourcesButton.addActionListener(event -> onResources.accept(enrollment));
        buttonRow.add(resourcesButton);

        if (activeSection) {
            JButton completeButton = UiTheme.primaryButton("Mark Complete");
            completeButton.setPreferredSize(new Dimension(148, 36));
            completeButton.addActionListener(event -> onComplete.accept(enrollment));
            buttonRow.add(completeButton);
        } else {
            JButton detailsButton = UiTheme.secondaryButton("View Details");
            detailsButton.setPreferredSize(new Dimension(128, 36));
            detailsButton.addActionListener(event -> onDetails.accept(enrollment));
            buttonRow.add(detailsButton);
        }

        row.add(titleLabel);
        row.add(Box.createVerticalStrut(6));
        row.add(metaLabel);
        row.add(Box.createVerticalStrut(12));
        row.add(statusLabel);
        row.add(Box.createVerticalStrut(16));
        row.add(buttonRow);
        return row;
    }

    private static JPanel baseRow() {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(true);
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private static JLabel styledTitle(String text, boolean plain) {
        JLabel titleLabel = new JLabel(plain ? text : wrapHtml(text, 300));
        titleLabel.setFont(plain ? new Font(Font.SANS_SERIF, Font.BOLD, 16) : UiTheme.BODY_FONT.deriveFont(Font.BOLD));
        titleLabel.setForeground(UiTheme.TAYLORS_RED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return titleLabel;
    }

    private static JLabel metaLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static String statusLabel(EnrollmentStatus status) {
        return status == EnrollmentStatus.COMPLETED ? "Completed" : "Registered";
    }

    private static String wrapHtml(String text, int maxWidth) {
        return "<html><body style='width:" + maxWidth + "px'>" + text + "</body></html>";
    }

    private static void installHoverClick(
            JPanel row,
            CourseEnrollment enrollment,
            Consumer<CourseEnrollment> onClick,
            JLabel... labels
    ) {
        Color defaultBorder = new Color(225, 225, 225);
        Color hoverBorder = UiTheme.TAYLORS_RED.brighter();
        MouseInputAdapter interactions = new MouseInputAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onClick.accept(enrollment);
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(hoverBorder),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(defaultBorder),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
        };
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(interactions);
        for (JLabel label : labels) {
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.addMouseListener(interactions);
        }
    }
}
