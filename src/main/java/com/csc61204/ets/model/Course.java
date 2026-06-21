package com.csc61204.ets.model;

/** Course. */
public class Course {

    private final String id;
    private final String title;
    private final String description;
    private final String domain;
    private final String category;
    private final CourseLevel level;
    private final String skillsTaught;
    private final String learningOutcome;

    public Course(
            String id,
            String title,
            String description,
            String domain,
            String category,
            CourseLevel level,
            String skillsTaught,
            String learningOutcome
    ) {
        this.id = id;
        this.title = title;
        this.description = description == null || description.isBlank()
                ? "A continuing education module for Taylor's alumni."
                : description;
        this.domain = domain == null || domain.isBlank()
                ? SkillDomainCatalog.resolveDomainForSkillFocus(category)
                : domain;
        this.category = category;
        this.level = level;
        this.skillsTaught = skillsTaught == null || skillsTaught.isBlank()
                ? category + " fundamentals"
                : skillsTaught;
        this.learningOutcome = learningOutcome == null || learningOutcome.isBlank()
                ? "Apply " + this.skillsTaught + " in professional practice."
                : learningOutcome;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDomain() {
        return domain;
    }

    public String getCategory() {
        return category;
    }

    /**
     * Specific skill focus area under the top-level skill domain.
     */
    public String getSkillFocus() {
        return category;
    }

    public CourseLevel getLevel() {
        return level;
    }

    public String getSkillsTaught() {
        return skillsTaught;
    }

    public String getLearningOutcome() {
        return learningOutcome;
    }
}
