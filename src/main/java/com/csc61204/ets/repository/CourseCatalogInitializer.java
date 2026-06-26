package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

/** Seeds the default catalog and migrates legacy course identifiers/domains. */
final class CourseCatalogInitializer {

    void initialize(CourseRepository courseRepository) {
        seedCourses(courseRepository);
        migrateCourseIdentifiers();
        backfillDomains();
    }

    private void seedCourses(CourseRepository courseRepository) {
        for (Course course : CourseCatalogSeeder.defaultCatalog()) {
            if (!CourseJdbcReader.existsByCategoryAndLevel(course.getCategory(), course.getLevel())) {
                courseRepository.save(course);
            }
        }
    }

    private void migrateCourseIdentifiers() {
        for (Course target : CourseCatalogSeeder.defaultCatalog()) {
            Optional<String> existingId = CourseJdbcReader.findIdByCategoryAndLevel(
                    target.getCategory(),
                    target.getLevel()
            );
            if (existingId.isEmpty()) {
                continue;
            }
            String oldId = existingId.get();
            if (oldId.equalsIgnoreCase(target.getId())) {
                continue;
            }
            updateCourseIdentifier(oldId, target.getId());
        }
    }

    private void updateCourseIdentifier(String oldId, String newId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            try (PreparedStatement enrollmentUpdate = connection.prepareStatement(
                    "UPDATE course_enrollments SET course_id = ? WHERE LOWER(course_id) = LOWER(?)"
            )) {
                enrollmentUpdate.setString(1, newId);
                enrollmentUpdate.setString(2, oldId);
                enrollmentUpdate.executeUpdate();
            }
            try (PreparedStatement courseUpdate = connection.prepareStatement(
                    "UPDATE courses SET id = ? WHERE LOWER(id) = LOWER(?)"
            )) {
                courseUpdate.setString(1, newId);
                courseUpdate.setString(2, oldId);
                courseUpdate.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to migrate course identifier.", exception);
        }
    }

    private void backfillDomains() {
        String sql = "UPDATE courses SET domain = ? WHERE LOWER(id) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Course course : CourseCatalogSeeder.defaultCatalog()) {
                statement.setString(1, course.getDomain());
                statement.setString(2, course.getId());
                statement.executeUpdate();
            }
            try (PreparedStatement legacyUpdate = connection.prepareStatement(
                    "UPDATE courses SET domain = ? WHERE domain IN ('Computing & Technology', 'Data & Security')"
            )) {
                legacyUpdate.setString(1, SkillDomainCatalog.COMPUTING);
                legacyUpdate.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to backfill course skill domains.", exception);
        }
    }
}
