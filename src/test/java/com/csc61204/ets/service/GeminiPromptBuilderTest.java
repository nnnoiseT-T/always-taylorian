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

class GeminiPromptBuilderTest {

    @Test
    void buildPrompt_includesAlumniAndSectionTitles() {
        User alumni = new User(UserRole.STUDENT, "Alumni Name", "a@b.com", "ID1", "N/A", "hash");
        List<CourseEnrollment> enrollments = List.of(sampleEnrollment());

        String prompt = GeminiPromptBuilder.buildPrompt(alumni, enrollments);

        assertAll(
                () -> assertTrue(prompt.contains("Alumni Name")),
                () -> assertTrue(prompt.contains("Learning Progress Overview")),
                () -> assertTrue(prompt.contains("Skill Gaps to Address")),
                () -> assertTrue(prompt.contains("Next Course Action Plan")),
                () -> assertTrue(prompt.contains("skill focus, level, medals"))
        );
    }

    @Test
    void buildPrompt_includesSkillFocusProgressFromRetrieval() {
        String prompt = GeminiPromptBuilder.buildPrompt(
                new User(UserRole.STUDENT, "Alumni", "a@b.com", "ID1", "N/A", "hash"),
                List.of(sampleEnrollment())
        );

        assertAll(
                () -> assertTrue(prompt.contains("Software Construction")),
                () -> assertTrue(prompt.contains("Bronze Medal"))
        );
    }

    private CourseEnrollment sampleEnrollment() {
        return new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Clean Code",
                "Software Construction",
                CourseLevel.BEGINNER,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );
    }
}
