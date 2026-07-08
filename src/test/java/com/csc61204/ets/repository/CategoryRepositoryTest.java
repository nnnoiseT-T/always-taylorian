package com.csc61204.ets.repository;

import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.service.AuthService;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryRepositoryTest extends DatabaseTestSupport {

    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository = new CategoryRepository();
        new AuthService(new UserRepository(), categoryRepository);
    }

    @Test
    void findOfferingsByDomain_returnsComputingOfferings() {
        var offerings = categoryRepository.findOfferingsByDomain(SkillDomainCatalog.COMPUTING);

        assertAll(
                () -> assertFalse(offerings.isEmpty()),
                () -> assertTrue(offerings.stream().allMatch(offering ->
                        SkillDomainCatalog.COMPUTING.equalsIgnoreCase(offering.getDomain())))
        );
    }

    @Test
    void findLecturerEmailForSkillFocus_returnsSeededLecturer() {
        assertTrue(categoryRepository.findLecturerEmailForSkillFocus("Software Construction").isPresent());
    }

    @Test
    void findDomainForSkillFocus_returnsComputing() {
        assertEquals(
                SkillDomainCatalog.COMPUTING,
                categoryRepository.findDomainForSkillFocus("Software Construction").orElseThrow()
        );
    }

    @Test
    void addCategoryAndDeleteByName_roundTrip() {
        String category = "Custom Skill " + UUID.randomUUID();

        categoryRepository.addCategory(category, SkillDomainCatalog.COMPUTING, "lecturer@test.edu");

        assertTrue(categoryRepository.exists(category));
        assertTrue(categoryRepository.deleteByName(category));
        assertFalse(categoryRepository.exists(category));
    }

    @Test
    void updateOffering_withUnknownSkillFocus_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryRepository.updateOffering("Missing Skill", SkillDomainCatalog.COMPUTING, "x@test.edu")
        );
    }

    @Test
    void findSkillFocusesForLecturer_returnsAssignedCourses() {
        assertFalse(categoryRepository.findSkillFocusesForLecturer("reema@alwaystaylorian.edu").isEmpty());
    }
}
