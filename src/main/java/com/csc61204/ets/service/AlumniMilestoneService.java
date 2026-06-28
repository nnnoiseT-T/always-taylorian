package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.MedalTier;
import com.csc61204.ets.model.MilestoneMedal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Derives medal tiers and completion messages from course levels. */
public class AlumniMilestoneService {

    /** Formats the medal message shown after course completion. */
    public String buildCompletionMilestoneMessage(CourseEnrollment completedEnrollment) {
        MedalTier tier = MedalTier.fromCourseLevel(completedEnrollment.getLevel());
        return "Congratulations! You earned the "
                + tier.getLabel()
                + " in "
                + completedEnrollment.getCategory()
                + " for completing "
                + completedEnrollment.getCourseTitle()
                + ".";
    }

    /** Maps a course level to its Bronze, Silver, or Gold tier. */
    public MedalTier resolveMedalTier(CourseLevel level) {
        return MedalTier.fromCourseLevel(level);
    }

    /** Returns distinct medals earned from completed enrollments. */
    public List<MilestoneMedal> buildMedalBoard(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> completed = enrollments == null ? List.of() : enrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt).reversed())
                .toList();

        Set<String> seen = new LinkedHashSet<>();
        List<MilestoneMedal> medals = new ArrayList<>();
        for (CourseEnrollment enrollment : completed) {
            MedalTier tier = MedalTier.fromCourseLevel(enrollment.getLevel());
            String key = enrollment.getCategory().toLowerCase() + "|" + tier.name();
            if (!seen.add(key)) {
                continue;
            }
            medals.add(new MilestoneMedal(
                    enrollment.getCategory(),
                    tier,
                    "Earned by completing a " + tier.getCourseLevel().displayName() + " course in "
                            + enrollment.getCategory() + ".",
                    true,
                    enrollment.getEnrolledAt()
            ));
        }

        medals.sort(Comparator
                .comparingInt((MilestoneMedal medal) -> medal.getTier().getCourseLevel().ordinal())
                .reversed()
                .thenComparing(MilestoneMedal::getEarnedAt, Comparator.reverseOrder())
                .thenComparing(MilestoneMedal::getCategory, String.CASE_INSENSITIVE_ORDER));
        return medals;
    }
}
