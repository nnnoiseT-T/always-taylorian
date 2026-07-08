package com.csc61204.ets.observer;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MilestoneNotifierTest {

    @Test
    void notifyMilestone_withCompletedEnrollment_notifiesObservers() {
        MilestoneNotifier notifier = new MilestoneNotifier();
        AtomicInteger count = new AtomicInteger();
        notifier.addObserver(enrollment -> count.incrementAndGet());

        notifier.notifyMilestone(completedEnrollment());

        assertEquals(1, count.get());
    }

    @Test
    void notifyMilestone_withRegisteredEnrollment_skipsObservers() {
        MilestoneNotifier notifier = new MilestoneNotifier();
        AtomicInteger count = new AtomicInteger();
        notifier.addObserver(enrollment -> count.incrementAndGet());

        CourseEnrollment registered = new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.REGISTERED,
                "msg",
                "details",
                LocalDateTime.now()
        );
        notifier.notifyMilestone(registered);

        assertEquals(0, count.get());
    }

    private CourseEnrollment completedEnrollment() {
        return new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Course",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "msg",
                "details",
                LocalDateTime.now()
        );
    }
}
