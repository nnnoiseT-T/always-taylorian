package com.csc61204.ets.model;

/** Bronze, Silver, and Gold tiers mapped to course levels. */
public enum MedalTier {
    BRONZE(CourseLevel.BEGINNER, "🥉", "Bronze Medal"),
    SILVER(CourseLevel.INTERMEDIATE, "🥈", "Silver Medal"),
    GOLD(CourseLevel.ADVANCED, "🥇", "Gold Medal");

    private final CourseLevel courseLevel;
    private final String icon;
    private final String label;

    MedalTier(CourseLevel courseLevel, String icon, String label) {
        this.courseLevel = courseLevel;
        this.icon = icon;
        this.label = label;
    }

    public CourseLevel getCourseLevel() {
        return courseLevel;
    }

    public String getIcon() {
        return icon;
    }

    public String getLabel() {
        return label;
    }

    public static MedalTier fromCourseLevel(CourseLevel level) {
        for (MedalTier tier : values()) {
            if (tier.courseLevel == level) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unsupported course level for medal tier: " + level);
    }
}
