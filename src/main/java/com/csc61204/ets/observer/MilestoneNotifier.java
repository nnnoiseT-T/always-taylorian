package com.csc61204.ets.observer;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;

import java.util.ArrayList;
import java.util.List;

/** Milestone notifier. */
public class MilestoneNotifier {

    private final List<MilestoneObserver> observers = new ArrayList<>();

    public void addObserver(MilestoneObserver observer) {
        observers.add(observer);
    }

    public void notifyMilestone(CourseEnrollment enrollment) {
        if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            return;
        }
        observers.forEach(observer -> observer.onMilestoneReached(enrollment));
    }
}
