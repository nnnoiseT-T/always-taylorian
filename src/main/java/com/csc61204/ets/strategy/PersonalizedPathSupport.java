package com.csc61204.ets.strategy;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Shared helpers for skill-focus gaps, domain exploration, and recommendation filtering. */
public final class PersonalizedPathSupport {

    private static final int MAX_RECOMMENDATIONS = 3;

    private PersonalizedPathSupport() {
    }

    static boolean hasCompletedCourses(List<CourseEnrollment> enrollmentHistory) {
        return enrollmentHistory.stream()
                .anyMatch(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED);
    }

    public static Set<String> excludedCourseIds(List<CourseEnrollment> enrollmentHistory) {
        Set<String> excluded = new LinkedHashSet<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() == EnrollmentStatus.COMPLETED
                    || enrollment.getStatus() == EnrollmentStatus.REGISTERED) {
                excluded.add(enrollment.getCourseId());
            }
        }
        return excluded;
    }

    public static Map<String, CourseLevel> highestCompletedLevelByFocus(List<CourseEnrollment> enrollmentHistory) {
        Map<String, CourseLevel> highestByFocus = new HashMap<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
                continue;
            }
            CourseLevel currentHighest = highestByFocus.get(enrollment.getCategory());
            if (currentHighest == null || enrollment.getLevel().ordinal() > currentHighest.ordinal()) {
                highestByFocus.put(enrollment.getCategory(), enrollment.getLevel());
            }
        }
        return highestByFocus;
    }

    static Map<String, Set<CourseLevel>> completedLevelsByFocus(List<CourseEnrollment> enrollmentHistory) {
        Map<String, Set<CourseLevel>> levelsByFocus = new HashMap<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
                continue;
            }
            levelsByFocus
                    .computeIfAbsent(enrollment.getCategory(), key -> new HashSet<>())
                    .add(enrollment.getLevel());
        }
        return levelsByFocus;
    }

    static Set<String> completedFocuses(List<CourseEnrollment> enrollmentHistory) {
        return highestCompletedLevelByFocus(enrollmentHistory).keySet();
    }

    public static Set<String> domainsWithCompletedCourses(List<CourseEnrollment> enrollmentHistory) {
        Set<String> domains = new LinkedHashSet<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
                continue;
            }
            domains.add(SkillDomainCatalog.resolveDomainForSkillFocus(enrollment.getCategory()));
        }
        return domains;
    }

    public static List<String> unexploredDomains(List<CourseEnrollment> enrollmentHistory) {
        Set<String> completedDomains = domainsWithCompletedCourses(enrollmentHistory);
        List<String> ordered = new ArrayList<>();
        for (String domain : explorationDomainOrder()) {
            if (!completedDomains.contains(domain)) {
                ordered.add(domain);
            }
        }
        return ordered;
    }

    private static List<String> explorationDomainOrder() {
        return List.of(
                SkillDomainCatalog.PROFESSIONAL_GROWTH,
                SkillDomainCatalog.SOCIAL_SCIENCE,
                SkillDomainCatalog.NATURAL_SCIENCE,
                SkillDomainCatalog.COMPUTING
        );
    }

    static String formatDomain(String domain) {
        return domain;
    }

    public static Optional<String> dominantDomainByCompletedCourseCount(List<CourseEnrollment> enrollmentHistory) {
        Map<String, Integer> countByDomain = new LinkedHashMap<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
                continue;
            }
            String domain = SkillDomainCatalog.resolveDomainForSkillFocus(enrollment.getCategory());
            countByDomain.merge(domain, 1, Integer::sum);
        }
        return countByDomain.entrySet().stream()
                .max(Comparator
                        .comparingInt(Map.Entry<String, Integer>::getValue)
                        .thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getKey);
    }

    public record SkillBalanceGap(String skillFocus, CourseLevel targetLevel) {
    }

    /**
     * Within a domain, collect every skill focus still missing the lowest incomplete level.
     */
    public static List<SkillBalanceGap> findAllSkillBalanceGapsInDomain(
            String domain,
            List<CourseEnrollment> enrollmentHistory
    ) {
        Map<String, Set<CourseLevel>> completedByFocus = completedLevelsByFocus(enrollmentHistory);
        List<String> focusesInDomain = SkillDomainCatalog.listSkillFocusesForDomain(domain);

        for (CourseLevel targetLevel : List.of(CourseLevel.BEGINNER, CourseLevel.INTERMEDIATE, CourseLevel.ADVANCED)) {
            List<String> gapFocuses = focusesInDomain.stream()
                    .filter(focus -> !hasActiveRegistrationInFocus(enrollmentHistory, focus))
                    .filter(focus -> !completedByFocus.getOrDefault(focus, Set.of()).contains(targetLevel))
                    .sorted()
                    .toList();
            if (!gapFocuses.isEmpty()) {
                return gapFocuses.stream()
                        .map(focus -> new SkillBalanceGap(focus, targetLevel))
                        .toList();
            }
        }
        return List.of();
    }

    static int completedCourseCountInFocus(List<CourseEnrollment> enrollmentHistory, String skillFocus) {
        return (int) enrollmentHistory.stream()
                .filter(enrollment -> enrollment.getStatus() == EnrollmentStatus.COMPLETED)
                .filter(enrollment -> enrollment.getCategory().equalsIgnoreCase(skillFocus))
                .count();
    }

    public static Optional<String> mostRecentSkillFocus(List<CourseEnrollment> enrollmentHistory) {
        return enrollmentHistory.stream()
                .max(Comparator.comparing(CourseEnrollment::getEnrolledAt))
                .map(CourseEnrollment::getCategory);
    }

    public static boolean hasActiveRegistrationInFocus(List<CourseEnrollment> enrollmentHistory, String skillFocus) {
        return enrollmentHistory.stream()
                .anyMatch(enrollment -> enrollment.getStatus() == EnrollmentStatus.REGISTERED
                        && enrollment.getCategory().equalsIgnoreCase(skillFocus));
    }

    static java.time.LocalDateTime lastActivityInFocus(List<CourseEnrollment> enrollmentHistory, String skillFocus) {
        return enrollmentHistory.stream()
                .filter(enrollment -> enrollment.getCategory().equalsIgnoreCase(skillFocus))
                .map(CourseEnrollment::getEnrolledAt)
                .max(Comparator.naturalOrder())
                .orElse(java.time.LocalDateTime.MIN);
    }

    public static CourseLevel nextLevel(CourseLevel completedLevel) {
        return switch (completedLevel) {
            case BEGINNER -> CourseLevel.INTERMEDIATE;
            case INTERMEDIATE -> CourseLevel.ADVANCED;
            case ADVANCED -> null;
        };
    }

    static Optional<Course> findAvailableCourse(
            List<Course> allCourses,
            String skillFocus,
            CourseLevel level,
            Set<String> excludedCourseIds
    ) {
        return allCourses.stream()
                .filter(course -> course.getSkillFocus().equalsIgnoreCase(skillFocus))
                .filter(course -> course.getLevel() == level)
                .filter(course -> !excludedCourseIds.contains(course.getId()))
                .min(Comparator.comparing(Course::getTitle));
    }

    static int maxRecommendations() {
        return MAX_RECOMMENDATIONS;
    }
}
