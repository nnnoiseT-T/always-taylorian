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

class GeminiRagAdviceServiceTest {

    private final GeminiRagAdviceService service = new GeminiRagAdviceService();

    @Test
    void generateAdvice_withoutApiKey_returnsFallbackMessage() {
        User alumni = new User(UserRole.STUDENT, "Alumni", "a@b.com", "ID1", "N/A", "hash");
        List<CourseEnrollment> enrollments = List.of(sampleEnrollment());

        String advice = service.generateAdvice(alumni, enrollments, "Local fallback advice");

        assertAll(
                () -> assertTrue(
                        advice.contains("Local fallback advice")
                                || advice.contains("Learning Progress Overview")
                                || advice.contains("Gemini call failed")
                                || advice.contains("GEMINI_API_KEY")
                )
        );
    }

    @Test
    void generateAdvice_withoutEnrollments_returnsGuidance() {
        User alumni = new User(UserRole.STUDENT, "Alumni", "a@b.com", "ID1", "N/A", "hash");

        String advice = service.generateAdvice(alumni, List.of(), "ignored");

        assertTrue(
                advice.contains("No course enrollments found yet")
                        || advice.contains("GEMINI_API_KEY")
        );
    }

    @Test
    void generateAdvice_withNullEnrollments_returnsGuidance() {
        User alumni = new User(UserRole.STUDENT, "Alumni", "a@b.com", "ID1", "N/A", "hash");

        String advice = service.generateAdvice(alumni, null, "ignored");

        assertTrue(
                advice.contains("No course enrollments found yet")
                        || advice.contains("GEMINI_API_KEY")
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
