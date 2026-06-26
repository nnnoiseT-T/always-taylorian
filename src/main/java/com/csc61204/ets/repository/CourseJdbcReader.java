package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Shared JDBC read helpers for the courses table. */
final class CourseJdbcReader {

    @FunctionalInterface
    interface SqlBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    private CourseJdbcReader() {
    }

    static Optional<Course> findOne(String sql, SqlBinder binder, String errorMessage) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(CourseRowMapper.mapCourse(resultSet));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(errorMessage, exception);
        }
    }

    static List<Course> findMany(String sql, SqlBinder binder, String errorMessage) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                ArrayList<Course> courses = new ArrayList<>();
                while (resultSet.next()) {
                    courses.add(CourseRowMapper.mapCourse(resultSet));
                }
                return courses;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(errorMessage, exception);
        }
    }

    static List<Course> findAll(String sql, String errorMessage) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            ArrayList<Course> courses = new ArrayList<>();
            while (resultSet.next()) {
                courses.add(CourseRowMapper.mapCourse(resultSet));
            }
            return courses;
        } catch (SQLException exception) {
            throw new IllegalStateException(errorMessage, exception);
        }
    }

    static Optional<String> findIdByCategoryAndLevel(String category, CourseLevel level) {
        String sql = """
                SELECT id
                FROM courses
                WHERE LOWER(category) = LOWER(?) AND level = ?
                LIMIT 1
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, level.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(resultSet.getString("id"));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read course id by category and level.", exception);
        }
    }

    static boolean existsByCategoryAndLevel(String category, CourseLevel level) {
        return findIdByCategoryAndLevel(category, level).isPresent();
    }
}
