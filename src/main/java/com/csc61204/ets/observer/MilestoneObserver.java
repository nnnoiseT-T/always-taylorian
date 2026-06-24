package com.csc61204.ets.observer;

import com.csc61204.ets.model.CourseEnrollment;

/** Observer contract for course-completion milestone events. */
public interface MilestoneObserver {

    /** Called when an alumni completes a course and earns a medal. */
    void onMilestoneReached(CourseEnrollment enrollment);
}
