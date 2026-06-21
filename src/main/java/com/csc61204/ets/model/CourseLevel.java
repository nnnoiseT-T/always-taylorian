package com.csc61204.ets.model;

/** Course level. */
public enum CourseLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED;

    public String displayName() {
        return switch (this) {
            case BEGINNER -> "Beginner";
            case INTERMEDIATE -> "Intermediate";
            case ADVANCED -> "Advanced";
        };
    }
}
