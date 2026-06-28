package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.repository.CourseLearningMaterialRepository;
import com.csc61204.ets.repository.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Lecturer learning materials and support entries per skill focus. */
public class CategoryContentService {

    private final CourseLearningMaterialRepository learningMaterialRepository;

    public CategoryContentService() {
        this(new CourseLearningMaterialRepository());
        seedDefaults("Software Construction");
        seedDefaults("Web Development Technologies");
        seedDefaults("Software Testing");
    }

    public CategoryContentService(CourseLearningMaterialRepository learningMaterialRepository) {
        this.learningMaterialRepository = learningMaterialRepository;
    }

    /** Builds the resource list shown after course registration. */
    public List<String> buildCourseResourceList(
            String courseTitle,
            String category,
            CourseLevel level,
            String skillsTaught,
            String learningOutcome
    ) {
        List<String> resources = new ArrayList<>();
        resources.add("Course: " + courseTitle);
        if (skillsTaught != null && !skillsTaught.isBlank()) {
            resources.add("Skills covered: " + skillsTaught);
        }
        if (learningOutcome != null && !learningOutcome.isBlank()) {
            resources.add("Learning outcome: " + learningOutcome);
        }

        String materials = getLearningMaterials(category, level);
        if (!materials.isBlank()) {
            resources.add("--- Lecturer materials (" + level.displayName() + ") ---");
            for (String line : materials.split("\\R")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    resources.add(trimmed);
                }
            }
        }

        resources.addAll(listLearningSupportEntries(category));
        return resources;
    }

    /** Returns lecturer-editable materials for a skill focus and level. */
    public String getLearningMaterials(String category, CourseLevel level) {
        return learningMaterialRepository.findMaterials(category, level).orElse("");
    }

    /** Persists lecturer-editable materials for a skill focus and level. */
    public void saveLearningMaterials(String category, CourseLevel level, String materials) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Course category is required.");
        }
        if (level == null) {
            throw new IllegalArgumentException("Course level is required.");
        }
        learningMaterialRepository.saveMaterials(category, level, materials);
    }

    /** Returns support links and notes for a skill focus. */
    public List<String> listLearningSupportEntries(String category) {
        String sql = """
                SELECT entry
                FROM learning_support_entries
                WHERE LOWER(category) = LOWER(?)
                ORDER BY id
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            try (ResultSet resultSet = statement.executeQuery()) {
                ArrayList<String> entries = new ArrayList<>();
                while (resultSet.next()) {
                    entries.add(resultSet.getString("entry"));
                }
                return entries;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read learning support entries from SQLite.", exception);
        }
    }

    /** Adds a support link or note for a skill focus. */
    public void addLearningSupportEntry(String category, String entry) {
        validateEntry(entry, "Learning support item");
        String sql = """
                INSERT INTO learning_support_entries (category, entry, created_at)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, entry.trim());
            statement.setString(3, LocalDateTime.now().toString());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save learning support entry into SQLite.", exception);
        }
    }

    /** Seeds default materials and support entries for a new skill focus. */
    public void ensureCategoryScope(String category) {
        seedDefaults(category);
    }

    private void seedDefaults(String category) {
        seedLevelMaterialsIfMissing(
                category,
                CourseLevel.BEGINNER,
                "Beginner study guide for " + category + ":\n"
                        + "- Review core concepts and terminology.\n"
                        + "- Complete the guided practice exercises.\n"
                        + "- Use the module checklist before attempting assessments."
        );
        seedLevelMaterialsIfMissing(
                category,
                CourseLevel.INTERMEDIATE,
                "Intermediate study guide for " + category + ":\n"
                        + "- Apply concepts to realistic workplace scenarios.\n"
                        + "- Compare alternative approaches and justify trade-offs.\n"
                        + "- Submit a short reflection on implementation challenges."
        );
        seedLevelMaterialsIfMissing(
                category,
                CourseLevel.ADVANCED,
                "Advanced study guide for " + category + ":\n"
                        + "- Lead a capstone-style application of the topic.\n"
                        + "- Evaluate quality, risk, and long-term maintainability.\n"
                        + "- Present recommendations to a professional audience."
        );
        seedSupportEntriesIfMissing(category);
    }

    private void seedLevelMaterialsIfMissing(String category, CourseLevel level, String defaultMaterials) {
        if (!learningMaterialRepository.exists(category, level)) {
            learningMaterialRepository.saveMaterials(category, level, defaultMaterials);
        }
    }

    private void seedSupportEntriesIfMissing(String category) {
        if (!listLearningSupportEntries(category).isEmpty()) {
            return;
        }
        addLearningSupportEntry(category, category + " reference reading list");
        addLearningSupportEntry(category, category + " tutorial and practice links");
    }

    private void validateEntry(String entry, String label) {
        if (entry == null || entry.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }
}
