package com.csc61204.ets.service;

import com.csc61204.ets.model.AlumniProfileSummary;
import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SkillProfileServiceTest {

    private final SkillProfileService service = new SkillProfileService(new AlumniMilestoneService());

    @Test
    void buildProfile_countsCompletedAndActiveEnrollments() {
        User alumni = new User(UserRole.STUDENT, "Alumni", "a@b.com", "ID1", "N/A", "hash");
        List<CourseEnrollment> enrollments = List.of(
                enrollment("Software Construction", EnrollmentStatus.COMPLETED),
                enrollment("Web Development Technologies", EnrollmentStatus.COMPLETED),
                enrollment("Software Testing", EnrollmentStatus.REGISTERED)
        );

        AlumniProfileSummary profile = service.buildProfile(alumni, enrollments);

        assertAll(
                () -> assertEquals(alumni, profile.getAlumni()),
                () -> assertEquals(2, profile.getCompletedCourses()),
                () -> assertEquals(1, profile.getActiveEnrollments()),
                () -> assertEquals(2, profile.getMilestoneMedals().size())
        );
    }

    @Test
    void buildProfile_withoutAlumni_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.buildProfile(null, List.of()));
    }

    private CourseEnrollment enrollment(String category, EnrollmentStatus status) {
        return new CourseEnrollment(
                "a@b.com",
                "C-01-B",
                "Course",
                category,
                CourseLevel.BEGINNER,
                status,
                "msg",
                "details",
                LocalDateTime.now()
        );
    }
}
