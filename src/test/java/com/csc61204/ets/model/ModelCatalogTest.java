package com.csc61204.ets.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelCatalogTest {

    @Test
    void skillDomainCatalog_listsAllDomains() {
        List<String> domains = SkillDomainCatalog.listDomains();

        assertAll(
                () -> assertEquals(4, domains.size()),
                () -> assertTrue(domains.contains(SkillDomainCatalog.COMPUTING)),
                () -> assertTrue(domains.contains(SkillDomainCatalog.PROFESSIONAL_GROWTH))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "Computing, Software Construction, true",
            "Computing, Project Management & Leadership, false",
            "Professional Growth, Project Management & Leadership, true"
    })
    void skillDomainCatalog_domainContainsSkillFocus(String domain, String focus, boolean expected) {
        assertEquals(expected, SkillDomainCatalog.domainContainsSkillFocus(domain, focus));
    }

    @ParameterizedTest
    @CsvSource({
            "Software Construction, Computing",
            "Project Management & Leadership, Professional Growth",
            "Scientific Literacy, Basic Natural Science"
    })
    void skillDomainCatalog_resolveDomainForSkillFocus(String focus, String expectedDomain) {
        assertEquals(expectedDomain, SkillDomainCatalog.resolveDomainForSkillFocus(focus));
    }

    @Test
    void skillDomainCatalog_normalizesLegacyDomainNames() {
        assertFalse(SkillDomainCatalog.listSkillFocusesForDomain("Computing & Technology").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "Computing, Software Construction, BEGINNER, C-01-B",
            "Professional Growth, Project Management & Leadership, INTERMEDIATE, PG-01-I",
            "Social Science, Social Research Methods, ADVANCED, SS-01-A"
    })
    void courseNumbering_formatsCourseIds(String domain, String focus, CourseLevel level, String expected) {
        assertEquals(expected, CourseNumbering.format(domain, focus, level));
    }

    @ParameterizedTest
    @EnumSource(CourseLevel.class)
    void courseLevel_displayName_isHumanReadable(CourseLevel level) {
        assertFalse(level.displayName().isBlank());
    }

    @ParameterizedTest
    @EnumSource(CourseLevel.class)
    void medalTier_mapsFromCourseLevel(CourseLevel level) {
        MedalTier tier = MedalTier.fromCourseLevel(level);
        assertEquals(level, tier.getCourseLevel());
    }

    @Test
    void courseNumbering_parseFocusIndex_readsNumericSegment() {
        assertEquals(3, CourseNumbering.parseFocusIndex("C-03-B"));
        assertEquals(0, CourseNumbering.parseFocusIndex("invalid"));
    }

    @Test
    void courseNumbering_focusIndex_unknownFocusThrows() {
        assertThrows(IllegalArgumentException.class, () -> CourseNumbering.focusIndex("Computing", "Unknown Focus"));
    }
}
