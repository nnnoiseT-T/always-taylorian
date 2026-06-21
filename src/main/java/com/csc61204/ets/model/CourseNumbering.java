package com.csc61204.ets.model;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Course numbering. */
public final class CourseNumbering {

    private static final Pattern COURSE_NUMBER_PATTERN = Pattern.compile("^([A-Z]+)-(\\d{2})-([BIA])$");

    private CourseNumbering() {
    }

    public static String format(String domain, String skillFocus, CourseLevel level) {
        return formatWithIndex(domainCode(domain), focusIndex(domain, skillFocus), level);
    }

    public static String formatWithIndex(String domain, int focusIndex, CourseLevel level) {
        return domainCode(domain) + "-" + String.format(Locale.ROOT, "%02d", focusIndex) + "-" + levelCode(level);
    }

    public static int focusIndex(String domain, String skillFocus) {
        List<String> focuses = SkillDomainCatalog.listSkillFocusesForDomain(domain);
        for (int index = 0; index < focuses.size(); index++) {
            if (focuses.get(index).equalsIgnoreCase(skillFocus)) {
                return index + 1;
            }
        }
        throw new IllegalArgumentException("Unknown skill focus: " + skillFocus);
    }

    public static int nextFocusIndex(String domain, List<Course> existingDomainCourses) {
        int maxIndex = existingDomainCourses.stream()
                .mapToInt(course -> parseFocusIndex(course.getId()))
                .max()
                .orElse(0);
        return maxIndex + 1;
    }

    public static int parseFocusIndex(String courseNumber) {
        Matcher matcher = COURSE_NUMBER_PATTERN.matcher(courseNumber == null ? "" : courseNumber.trim().toUpperCase(Locale.ROOT));
        if (!matcher.matches()) {
            return 0;
        }
        return Integer.parseInt(matcher.group(2));
    }

    public static String domainCode(String domain) {
        String normalized = SkillDomainCatalog.listDomains().stream()
                .filter(item -> item.equalsIgnoreCase(domain))
                .findFirst()
                .orElse(domain == null ? "" : domain);
        return switch (normalized) {
            case SkillDomainCatalog.COMPUTING -> "C";
            case SkillDomainCatalog.PROFESSIONAL_GROWTH -> "PG";
            case SkillDomainCatalog.SOCIAL_SCIENCE -> "SS";
            case SkillDomainCatalog.NATURAL_SCIENCE -> "NS";
            default -> normalized.isBlank()
                    ? "X"
                    : normalized.substring(0, Math.min(2, normalized.length())).toUpperCase(Locale.ROOT);
        };
    }

    private static String levelCode(CourseLevel level) {
        return switch (level) {
            case BEGINNER -> "B";
            case INTERMEDIATE -> "I";
            case ADVANCED -> "A";
        };
    }
}
