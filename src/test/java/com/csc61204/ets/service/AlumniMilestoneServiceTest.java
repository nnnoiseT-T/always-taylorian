package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.MedalTier;
import com.csc61204.ets.model.MilestoneMedal;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlumniMilestoneServiceTest {

    private final AlumniMilestoneService service = new AlumniMilestoneService();

    @Test
    void buildCompletionMilestoneMessage_mentionsMedalAndCourse() {
        CourseEnrollment completed = enrollment("C-01-B", "Software Construction", CourseLevel.BEGINNER);

        String message = service.buildCompletionMilestoneMessage(completed);

        assertAll(
                () -> assertTrue(message.contains("Bronze Medal")),
                () -> assertTrue(message.contains("Software Construction")),
                () -> assertTrue(message.contains("C-01-B title"))
        );
    }

    @Test
    void resolveMedalTier_matchesCourseLevel() {
        assertEquals(MedalTier.SILVER, service.resolveMedalTier(CourseLevel.INTERMEDIATE));
    }

    @Test
    void buildMedalBoard_deduplicatesCategoryAndTier() {
        List<CourseEnrollment> history = List.of(
                enrollment("C-01-B", "Software Construction", CourseLevel.BEGINNER),
                enrollment("C-01-I", "Software Construction", CourseLevel.INTERMEDIATE),
                enrollment("C-02-B", "Web Development Technologies", CourseLevel.BEGINNER)
        );

        List<MilestoneMedal> medals = service.buildMedalBoard(history);

        assertAll(
                () -> assertEquals(3, medals.size()),
                () -> assertTrue(medals.stream().anyMatch(medal -> medal.getTier() == MedalTier.BRONZE)),
                () -> assertTrue(medals.stream().anyMatch(medal -> medal.getTier() == MedalTier.SILVER))
        );
    }

    private CourseEnrollment enrollment(String courseId, String category, CourseLevel level) {
        return new CourseEnrollment(
                "student@taylors.edu.my",
                courseId,
                courseId + " title",
                category,
                level,
                EnrollmentStatus.COMPLETED,
                "Done",
                "Details",
                LocalDateTime.now()
        );
    }
}
