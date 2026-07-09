package com.csc61204.ets.service;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseRecommendation;
import com.csc61204.ets.model.EnrollmentStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningPathLevelRulesTest {

    @Test
    void resolveNextSelectableLevel_withNoHistory_returnsBeginner() {
        CourseLevel level = LearningPathLevelRules.resolveNextSelectableLevel(
                "Software Construction",
                List.of()
        );

        assertEquals(CourseLevel.BEGINNER, level);
    }

    @Test
    void resolveNextSelectableLevel_afterBeginnerComplete_returnsIntermediate() {
        List<CourseEnrollment> history = List.of(completed("Software Construction", CourseLevel.BEGINNER));

        CourseLevel level = LearningPathLevelRules.resolveNextSelectableLevel("Software Construction", history);

        assertEquals(CourseLevel.INTERMEDIATE, level);
    }

    @Test
    void resolveNextSelectableLevel_afterAllLevelsComplete_returnsNull() {
        List<CourseEnrollment> history = List.of(
                completed("Software Construction", CourseLevel.BEGINNER),
                completed("Software Construction", CourseLevel.INTERMEDIATE),
                completed("Software Construction", CourseLevel.ADVANCED)
        );

        assertNull(LearningPathLevelRules.resolveNextSelectableLevel("Software Construction", history));
    }

    @Test
    void completedLevelsInFocus_ignoresOtherSkillsAndRegisteredStatus() {
        List<CourseEnrollment> history = List.of(
                completed("Software Construction", CourseLevel.BEGINNER),
                registered("Web Development Technologies", CourseLevel.BEGINNER),
                completed("Web Development Technologies", CourseLevel.BEGINNER)
        );

        var levels = LearningPathLevelRules.completedLevelsInFocus("Software Construction", history);

        assertAll(
                () -> assertEquals(1, levels.size()),
                () -> assertTrue(levels.contains(CourseLevel.BEGINNER))
        );
    }

    private CourseEnrollment completed(String skillFocus, CourseLevel level) {
        return enrollment(skillFocus, level, EnrollmentStatus.COMPLETED);
    }

    private CourseEnrollment registered(String skillFocus, CourseLevel level) {
        return enrollment(skillFocus, level, EnrollmentStatus.REGISTERED);
    }

    private CourseEnrollment enrollment(String skillFocus, CourseLevel level, EnrollmentStatus status) {
        return new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Course",
                skillFocus,
                level,
                status,
                "msg",
                "details",
                LocalDateTime.now()
        );
    }
}
