package com.csc61204.ets.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Skill domain catalog. */
public final class SkillDomainCatalog {

    public static final String COMPUTING = "Computing";
    public static final String PROFESSIONAL_GROWTH = "Professional Growth";
    public static final String SOCIAL_SCIENCE = "Social Science";
    public static final String NATURAL_SCIENCE = "Basic Natural Science";

    /** @deprecated Use {@link #COMPUTING}. */
    @Deprecated
    public static final String COMPUTING_AND_TECHNOLOGY = COMPUTING;

    /** @deprecated Merged into {@link #COMPUTING}. */
    @Deprecated
    public static final String DATA_AND_SECURITY = COMPUTING;

    private static final Map<String, List<String>> DOMAIN_TO_SKILL_FOCUSES = new LinkedHashMap<>();

    static {
        DOMAIN_TO_SKILL_FOCUSES.put(
                COMPUTING,
                List.of(
                        "Software Construction",
                        "Web Development Technologies",
                        "Software Testing",
                        "Data Analytics",
                        "Cybersecurity"
                )
        );
        DOMAIN_TO_SKILL_FOCUSES.put(
                PROFESSIONAL_GROWTH,
                List.of(
                        "Project Management & Leadership",
                        "Professional Communication",
                        "Career Development & Networking",
                        "Innovation & Entrepreneurship"
                )
        );
        DOMAIN_TO_SKILL_FOCUSES.put(
                SOCIAL_SCIENCE,
                List.of(
                        "Social Research Methods",
                        "Behaviour & Society",
                        "Economics & Public Policy",
                        "Cultural Studies & Diversity"
                )
        );
        DOMAIN_TO_SKILL_FOCUSES.put(
                NATURAL_SCIENCE,
                List.of(
                        "Scientific Literacy",
                        "Environment & Sustainability",
                        "Physics in Everyday Life",
                        "Life Sciences for Professionals"
                )
        );
    }

    private SkillDomainCatalog() {
    }

    public static List<String> listDomains() {
        return List.copyOf(DOMAIN_TO_SKILL_FOCUSES.keySet());
    }

    public static List<String> listSkillFocusesForDomain(String domain) {
        String normalized = normalizeDomain(domain);
        return DOMAIN_TO_SKILL_FOCUSES.getOrDefault(normalized, List.of());
    }

    public static String resolveDomainForSkillFocus(String skillFocus) {
        for (Map.Entry<String, List<String>> entry : DOMAIN_TO_SKILL_FOCUSES.entrySet()) {
            for (String focus : entry.getValue()) {
                if (focus.equalsIgnoreCase(skillFocus)) {
                    return entry.getKey();
                }
            }
        }
        return skillFocus;
    }

    public static boolean domainContainsSkillFocus(String domain, String skillFocus) {
        return listSkillFocusesForDomain(domain).stream()
                .anyMatch(focus -> focus.equalsIgnoreCase(skillFocus));
    }

    public static int totalCourseSlotsForDomain(String domain) {
        return Math.max(1, listSkillFocusesForDomain(domain).size() * 3);
    }

    private static String normalizeDomain(String domain) {
        if (domain == null) {
            return "";
        }
        if ("Computing & Technology".equalsIgnoreCase(domain) || "Data & Security".equalsIgnoreCase(domain)) {
            return COMPUTING;
        }
        return domain;
    }
}
