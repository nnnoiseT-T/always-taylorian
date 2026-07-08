package com.csc61204.ets.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CourseModelTest {

    @Test
    void course_appliesDefaultDescriptionAndDomain() {
        Course course = new Course(
                "C-99-B",
                "Custom Course",
                "",
                "",
                "Custom Skill Focus",
                CourseLevel.BEGINNER,
                "",
                ""
        );

        assertAll(
                () -> assertEquals("Custom Skill Focus", course.getSkillFocus()),
                () -> assertEquals("Custom Skill Focus", course.getCategory()),
                () -> assertEquals("Custom Skill Focus fundamentals", course.getSkillsTaught()),
                () -> assertEquals("A continuing education module for Taylor's alumni.", course.getDescription())
        );
    }
}
