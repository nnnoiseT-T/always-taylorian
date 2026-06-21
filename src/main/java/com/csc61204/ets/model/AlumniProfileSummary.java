package com.csc61204.ets.model;

import java.util.List;

/** Alumni profile summary. */
public class AlumniProfileSummary {

    private final User alumni;
    private final int completedCourses;
    private final int activeEnrollments;
    private final List<MilestoneMedal> milestoneMedals;

    public AlumniProfileSummary(
            User alumni,
            int completedCourses,
            int activeEnrollments,
            List<MilestoneMedal> milestoneMedals
    ) {
        this.alumni = alumni;
        this.completedCourses = completedCourses;
        this.activeEnrollments = activeEnrollments;
        this.milestoneMedals = List.copyOf(milestoneMedals);
    }

    public User getAlumni() {
        return alumni;
    }

    public int getCompletedCourses() {
        return completedCourses;
    }

    public int getActiveEnrollments() {
        return activeEnrollments;
    }

    public List<MilestoneMedal> getMilestoneMedals() {
        return milestoneMedals;
    }
}
