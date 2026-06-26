package com.csc61204.ets.repository;

import com.csc61204.ets.model.CourseLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/** Course learning material repository. */
public class CourseLearningMaterialRepository {

    public Optional<String> findMaterials(String category, CourseLevel level) {
        String sql = """
                SELECT materials
                FROM course_learning_materials
                WHERE LOWER(category) = LOWER(?) AND level = ?
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, level.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.ofNullable(resultSet.getString("materials"));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read course learning materials.", exception);
        }
    }

    public void saveMaterials(String category, CourseLevel level, String materials) {
        String sql = """
                INSERT INTO course_learning_materials (category, level, materials, updated_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(category, level) DO UPDATE SET
                    materials = excluded.materials,
                    updated_at = excluded.updated_at
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, level.name());
            statement.setString(3, materials == null ? "" : materials.trim());
            statement.setString(4, LocalDateTime.now().toString());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save course learning materials.", exception);
        }
    }

    /** Returns whether a skill focus exists in the catalog. */
    public boolean exists(String category, CourseLevel level) {
        return findMaterials(category, level).isPresent();
    }
}
