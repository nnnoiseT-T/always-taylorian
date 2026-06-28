package com.csc61204.ets.service;

import com.csc61204.ets.model.AlumniProfileSummary;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.User;

import java.util.List;

/** Builds alumni profile summaries from enrollments and milestone medals. */
public class SkillProfileService {

    private final AlumniMilestoneService alumniMilestoneService;

    public SkillProfileService(AlumniMilestoneService alumniMilestoneService) {
        this.alumniMilestoneService = alumniMilestoneService;
    }

    /** Builds medals and counts for the alumni skill profile screen. */
    public AlumniProfileSummary buildProfile(User alumni, List<CourseEnrollment> enrollments) {
        if (alumni == null) {
            throw new IllegalArgumentException("Alumni user is required.");
        }

        List<CourseEnrollment> safeEnrollments = enrollments == null ? List.of() : enrollments;
        long completedCount = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        long activeCount = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.REGISTERED)
                .count();

        return new AlumniProfileSummary(
                alumni,
                (int) completedCount,
                (int) activeCount,
                alumniMilestoneService.buildMedalBoard(safeEnrollments)
        );
    }
}
