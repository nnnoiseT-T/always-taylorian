package com.csc61204.ets.observer;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.MedalTier;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Swing observer that shows a medal dialog when a course is completed. */
public class MilestoneDialogObserver implements MilestoneObserver {

    private final Component parent;

    public MilestoneDialogObserver(Component parent) {
        this.parent = parent;
    }

    @Override
    public void onMilestoneReached(CourseEnrollment enrollment) {
        MedalTier tier = MedalTier.fromCourseLevel(enrollment.getLevel());
        JOptionPane.showMessageDialog(
                parent,
                tier.getIcon() + " " + enrollment.getMilestoneMessage()
                        + "\n\nOpen Alumni Profile to view all your medals.",
                tier.getLabel() + " Unlocked",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
