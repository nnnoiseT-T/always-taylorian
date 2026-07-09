package com.csc61204.ets.service;

import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.repository.UserRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminCatalogServiceTest extends DatabaseTestSupport {

    private AdminCatalogService adminCatalogService;

    @BeforeEach
    void setUp() {
        UserRepository userRepository = new UserRepository();
        CategoryRepository categoryRepository = new CategoryRepository();
        new AuthService(userRepository, categoryRepository);
        CourseRepository courseRepository = new CourseRepository();
        CourseEnrollmentRepository enrollmentRepository = new CourseEnrollmentRepository();
        CategoryContentService categoryContentService = new CategoryContentService();
        adminCatalogService = new AdminCatalogService(
                categoryRepository,
                courseRepository,
                enrollmentRepository,
                userRepository,
                categoryContentService
        );
    }

    @Test
    void listCourseOfferings_includesSeededCatalog() {
        assertFalse(adminCatalogService.listCourseOfferings().isEmpty());
    }

    @Test
    void createCourseOffering_addsNewSkillFocus() {
        String lecturerEmail = "reema@alwaystaylorian.edu";
        String courseName = "Test Offering " + UUID.randomUUID();

        adminCatalogService.createCourseOffering(SkillDomainCatalog.COMPUTING, courseName, lecturerEmail);

        assertTrue(adminCatalogService.listCourseOfferings().stream()
                .anyMatch(offering -> offering.getSkillFocus().equalsIgnoreCase(courseName)));
    }

    @Test
    void createCourseOffering_withDuplicateName_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> adminCatalogService.createCourseOffering(
                        SkillDomainCatalog.COMPUTING,
                        "Software Construction",
                        "reema@alwaystaylorian.edu"
                )
        );
    }

    @Test
    void deleteCourseOffering_removesCustomCourse() {
        String courseName = "Delete Me " + UUID.randomUUID();
        adminCatalogService.createCourseOffering(
                SkillDomainCatalog.COMPUTING,
                courseName,
                "reema@alwaystaylorian.edu"
        );

        adminCatalogService.deleteCourseOffering(courseName);

        assertFalse(adminCatalogService.listCourseOfferings().stream()
                .anyMatch(offering -> offering.getSkillFocus().equalsIgnoreCase(courseName)));
    }

    @Test
    void findLecturerNameForSkillFocus_returnsAssignedLecturer() {
        var lecturerName = adminCatalogService.findLecturerNameForSkillFocus("Software Construction");

        assertTrue(lecturerName.isPresent());
        assertFalse(lecturerName.get().isBlank());
    }

    @Test
    void listAssignedSkillFocuses_forDemoLecturer_includesSoftwareConstruction() {
        var focuses = adminCatalogService.listAssignedSkillFocuses("reema@alwaystaylorian.edu");

        assertAll(
                () -> assertFalse(focuses.isEmpty()),
                () -> assertTrue(focuses.stream().anyMatch("Software Construction"::equalsIgnoreCase))
        );
    }
}
