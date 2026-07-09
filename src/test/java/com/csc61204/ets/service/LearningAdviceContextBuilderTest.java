package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningAdviceContextBuilderTest {

    @Test
    void buildProgressSummary_includesMedalsAndSkillFocusLevels() {
        String summary = LearningAdviceContextBuilder.buildProgressSummary(List.of(
                completed("C-01-B", "Software Construction", CourseLevel.BEGINNER),
                registered("C-02-B", "Web Development Technologies", CourseLevel.BEGINNER)
        ));

        assertAll(
                () -> assertTrue(summary.contains("Bronze Medal")),
                () -> assertTrue(summary.contains("Software Construction")),
                () -> assertTrue(summary.contains("Beginner")),
                () -> assertTrue(summary.contains("Active registrations: 1"))
        );
    }

    @Test
    void buildSkillGapSummary_suggestsIntermediateAfterBeginnerComplete() {
        String summary = LearningAdviceContextBuilder.buildSkillGapSummary(List.of(
                completed("C-01-B", "Software Construction", CourseLevel.BEGINNER)
        ));

        assertTrue(summary.contains("Intermediate"));
    }

    @Test
    void buildSkillGapSummary_withNoHistory_suggestsComputingBeginner() {
        assertTrue(LearningAdviceContextBuilder.buildSkillGapSummary(List.of())
                .contains("Beginner"));
    }

    @Test
    void buildLocalFallbackAdvice_usesThreeSectionHeadings() {
        String advice = LearningAdviceContextBuilder.buildLocalFallbackAdvice(List.of(
                completed("C-01-B", "Software Construction", CourseLevel.BEGINNER)
        ));

        assertAll(
                () -> assertTrue(advice.contains("Learning Progress Overview")),
                () -> assertTrue(advice.contains("Skill Gaps to Address")),
                () -> assertTrue(advice.contains("Next Course Action Plan")),
                () -> assertTrue(advice.contains("Offline advice"))
        );
    }

    @Test
    void buildLocalFallbackAdvice_withNoEnrollments_guidanceForFirstCourse() {
        String advice = LearningAdviceContextBuilder.buildLocalFallbackAdvice(List.of());

        assertTrue(advice.contains("Software Construction"));
    }

    private CourseEnrollment completed(String courseId, String skillFocus, CourseLevel level) {
        return new CourseEnrollment(
                "a@b.com",
                courseId,
                courseId + " title",
                skillFocus,
                level,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );
    }

    private CourseEnrollment registered(String courseId, String skillFocus, CourseLevel level) {
        return new CourseEnrollment(
                "a@b.com",
                courseId,
                courseId + " title",
                skillFocus,
                level,
                EnrollmentStatus.REGISTERED,
                "Registered",
                "Details",
                LocalDateTime.now()
        );
    }
}
