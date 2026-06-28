package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Rules for determining the next selectable course level in a skill focus. */
final class LearningPathLevelRules {

    private LearningPathLevelRules() {
    }

    static CourseLevel resolveNextSelectableLevel(String skillFocus, List<CourseEnrollment> enrollmentHistory) {
        Set<CourseLevel> completedLevels = completedLevelsInFocus(skillFocus, enrollmentHistory);
        if (!completedLevels.contains(CourseLevel.BEGINNER)) {
            return CourseLevel.BEGINNER;
        }
        if (!completedLevels.contains(CourseLevel.INTERMEDIATE)) {
            return CourseLevel.INTERMEDIATE;
        }
        if (!completedLevels.contains(CourseLevel.ADVANCED)) {
            return CourseLevel.ADVANCED;
        }
        return null;
    }

    static Set<CourseLevel> completedLevelsInFocus(String skillFocus, List<CourseEnrollment> enrollmentHistory) {
        Set<CourseLevel> completedLevels = new HashSet<>();
        for (CourseEnrollment enrollment : enrollmentHistory) {
            if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
                continue;
            }
            if (!enrollment.getCategory().equalsIgnoreCase(skillFocus)) {
                continue;
            }
            completedLevels.add(enrollment.getLevel());
        }
        return completedLevels;
    }
}
