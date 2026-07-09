package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.repository.CourseLearningMaterialRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryContentServiceTest extends DatabaseTestSupport {

    private CategoryContentService categoryContentService;

    @BeforeEach
    void setUp() {
        categoryContentService = new CategoryContentService(new CourseLearningMaterialRepository());
    }

    @Test
    void buildCourseResourceList_includesTitleSkillsAndSupportEntries() {
        var resources = categoryContentService.buildCourseResourceList(
                "Clean Code",
                "Software Construction",
                CourseLevel.BEGINNER,
                "Refactoring",
                "Write cleaner code"
        );

        assertAll(
                () -> assertTrue(resources.stream().anyMatch(line -> line.contains("Clean Code"))),
                () -> assertTrue(resources.stream().anyMatch(line -> line.contains("Refactoring"))),
                () -> assertFalse(resources.isEmpty())
        );
    }

    @Test
    void saveLearningMaterials_persistsAndReadsBack() {
        categoryContentService.saveLearningMaterials(
                "Software Construction",
                CourseLevel.BEGINNER,
                "Chapter 1 notes"
        );

        assertTrue(categoryContentService.getLearningMaterials("Software Construction", CourseLevel.BEGINNER)
                .contains("Chapter 1 notes"));
    }

    @Test
    void addLearningSupportEntry_persistsEntry() {
        categoryContentService.addLearningSupportEntry("Software Construction", "Extra reading list");

        assertTrue(categoryContentService.listLearningSupportEntries("Software Construction")
                .contains("Extra reading list"));
    }

    @Test
    void saveLearningMaterials_withoutCategory_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryContentService.saveLearningMaterials("", CourseLevel.BEGINNER, "notes")
        );
    }
}
