package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.MilestoneMedal;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.strategy.PersonalizedPathSupport;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Builds SQLite retrieval summaries for AI advice and offline fallback text. */
public final class LearningAdviceContextBuilder {

    private static final AlumniMilestoneService MILESTONE_SERVICE = new AlumniMilestoneService();

    private LearningAdviceContextBuilder() {
    }

    static String buildProgressSummary(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> safeEnrollments = safeList(enrollments);
        if (safeEnrollments.isEmpty()) {
            return "- No enrollments recorded yet.";
        }

        long completedCount = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        long activeCount = safeEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.REGISTERED)
                .count();

        StringBuilder builder = new StringBuilder();
        builder.append("- Total enrollments: ").append(safeEnrollments.size()).append("\n");
        builder.append("- Completed courses: ").append(completedCount).append("\n");
        builder.append("- Active registrations: ").append(activeCount).append("\n");

        List<MilestoneMedal> medals = MILESTONE_SERVICE.buildMedalBoard(safeEnrollments);
        if (medals.isEmpty()) {
            builder.append("- Medals earned: none yet\n");
        } else {
            builder.append("- Medals earned:\n");
            for (MilestoneMedal medal : medals) {
                builder.append("  * ")
                        .append(medal.getTier().getLabel())
                        .append(" in ")
                        .append(medal.getCategory())
                        .append("\n");
            }
        }

        builder.append("- Progress by skill focus:\n");
        Map<String, CourseLevel> highestByFocus = PersonalizedPathSupport.highestCompletedLevelByFocus(safeEnrollments);
        if (highestByFocus.isEmpty()) {
            builder.append("  * No completed skill focus yet\n");
        } else {
            highestByFocus.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER))
                    .forEach(entry -> {
                        builder.append("  * ")
                                .append(entry.getKey())
                                .append(": highest completed ")
                                .append(entry.getValue().displayName());
                        if (PersonalizedPathSupport.hasActiveRegistrationInFocus(safeEnrollments, entry.getKey())) {
                            builder.append(" (active registration in progress)");
                        }
                        builder.append("\n");
                    });
        }

        builder.append("- Skill domains touched: ");
        builder.append(String.join(
                ", ",
                PersonalizedPathSupport.domainsWithCompletedCourses(safeEnrollments)
        ));
        if (PersonalizedPathSupport.domainsWithCompletedCourses(safeEnrollments).isEmpty()) {
            builder.append("none yet");
        }
        return builder.toString().trim();
    }

    static String buildSkillGapSummary(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> safeEnrollments = safeList(enrollments);
        if (safeEnrollments.isEmpty()) {
            return "- Start with a Beginner course in any skill focus within Computing.";
        }

        StringBuilder builder = new StringBuilder();

        List<String> unexploredDomains = PersonalizedPathSupport.unexploredDomains(safeEnrollments);
        if (!unexploredDomains.isEmpty()) {
            builder.append("- Unexplored skill domains: ")
                    .append(String.join(", ", unexploredDomains))
                    .append("\n");
        }

        String gapDomain = PersonalizedPathSupport.dominantDomainByCompletedCourseCount(safeEnrollments)
                .orElse(SkillDomainCatalog.COMPUTING);
        List<PersonalizedPathSupport.SkillBalanceGap> balanceGaps =
                PersonalizedPathSupport.findAllSkillBalanceGapsInDomain(gapDomain, safeEnrollments);
        if (!balanceGaps.isEmpty()) {
            builder.append("- Missing ")
                    .append(gapDomain)
                    .append(" courses at the same level (skill-balance view):\n");
            for (PersonalizedPathSupport.SkillBalanceGap gap : balanceGaps.stream().limit(6).toList()) {
                builder.append("  * ")
                        .append(gap.skillFocus())
                        .append(": ")
                        .append(gap.targetLevel().displayName())
                        .append("\n");
            }
        }

        builder.append("- Next level upgrades within completed skill focuses:\n");
        boolean anyUpgrade = false;
        for (Map.Entry<String, CourseLevel> entry : PersonalizedPathSupport.highestCompletedLevelByFocus(safeEnrollments)
                .entrySet()) {
            CourseLevel nextLevel = PersonalizedPathSupport.nextLevel(entry.getValue());
            if (nextLevel == null) {
                continue;
            }
            if (PersonalizedPathSupport.hasActiveRegistrationInFocus(safeEnrollments, entry.getKey())) {
                continue;
            }
            anyUpgrade = true;
            builder.append("  * ")
                    .append(entry.getKey())
                    .append(": complete ")
                    .append(nextLevel.displayName())
                    .append(" after ")
                    .append(entry.getValue().displayName())
                    .append("\n");
        }
        if (!anyUpgrade) {
            builder.append("  * No immediate level upgrade pending in current focuses\n");
        }

        return builder.toString().trim();
    }

    /** Builds offline three-section advice from SQLite enrollments. */
    public static String buildLocalFallbackAdvice(List<CourseEnrollment> enrollments) {
        List<CourseEnrollment> safeEnrollments = safeList(enrollments);
        if (safeEnrollments.isEmpty()) {
            return """
                    Learning Progress Overview
                    You have not enrolled in any courses yet. Browse courses under Computing to begin your \
                    lifelong learning journey.

                    Skill Gaps to Address
                    Start with a Beginner course in Software Construction or another Computing skill focus.

                    Next Course Action Plan
                    Open Course Selection, choose Computing and a specific skill, then register for the \
                    Beginner module.
                    """;
        }

        String progressSummary = buildProgressSummary(safeEnrollments);
        String gapSummary = buildSkillGapSummary(safeEnrollments);
        Optional<String> focusSuggestion = suggestPrimaryFocus(safeEnrollments);

        StringBuilder builder = new StringBuilder();
        builder.append("Learning Progress Overview\n");
        builder.append(formatForAlumni(progressSummary)).append("\n\n");

        builder.append("Skill Gaps to Address\n");
        builder.append(formatForAlumni(gapSummary)).append("\n\n");

        builder.append("Next Course Action Plan\n");
        focusSuggestion.ifPresentOrElse(
                focus -> builder.append("Prioritise your next session in ")
                        .append(focus)
                        .append(". Register for the next eligible level, or explore a new skill domain ")
                        .append("to broaden your alumni profile."),
                () -> builder.append("Review your active registrations and complete in-progress courses first.")
        );
        builder.append("\n\n[Offline advice generated from your SQLite enrollment history.]");
        return builder.toString().trim();
    }

    private static Optional<String> suggestPrimaryFocus(List<CourseEnrollment> enrollments) {
        List<PersonalizedPathSupport.SkillBalanceGap> gaps = PersonalizedPathSupport.findAllSkillBalanceGapsInDomain(
                PersonalizedPathSupport.dominantDomainByCompletedCourseCount(enrollments)
                        .orElse(SkillDomainCatalog.COMPUTING),
                enrollments
        );
        if (!gaps.isEmpty()) {
            return Optional.of(gaps.get(0).skillFocus() + " (" + gaps.get(0).targetLevel().displayName() + ")");
        }

        for (Map.Entry<String, CourseLevel> entry : PersonalizedPathSupport.highestCompletedLevelByFocus(enrollments)
                .entrySet()) {
            CourseLevel nextLevel = PersonalizedPathSupport.nextLevel(entry.getValue());
            if (nextLevel != null && !PersonalizedPathSupport.hasActiveRegistrationInFocus(enrollments, entry.getKey())) {
                return Optional.of(entry.getKey() + " (" + nextLevel.displayName() + ")");
            }
        }

        List<String> unexplored = PersonalizedPathSupport.unexploredDomains(enrollments);
        if (!unexplored.isEmpty()) {
            String domain = unexplored.get(0);
            List<String> focuses = SkillDomainCatalog.listSkillFocusesForDomain(domain);
            if (!focuses.isEmpty()) {
                return Optional.of(focuses.get(0) + " in " + domain);
            }
        }
        return PersonalizedPathSupport.mostRecentSkillFocus(enrollments);
    }

    private static String formatForAlumni(String retrievedSummary) {
        return retrievedSummary.lines()
                .map(line -> line.startsWith("-") || line.startsWith("  *") ? line : "- " + line)
                .collect(Collectors.joining("\n"));
    }

    private static List<CourseEnrollment> safeList(List<CourseEnrollment> enrollments) {
        if (enrollments == null || enrollments.isEmpty()) {
            return List.of();
        }
        return enrollments.stream()
                .sorted(Comparator.comparing(CourseEnrollment::getEnrolledAt))
                .toList();
    }
}
