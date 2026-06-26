package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseNumbering;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Course persistence and catalog queries. */
public class CourseRepository {

    public CourseRepository() {
        new CourseCatalogInitializer().initialize(this);
    }

    /** Finds a record by primary key. */
    public Optional<Course> findById(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            return Optional.empty();
        }
        return CourseJdbcReader.findOne(
                "SELECT " + CourseRowMapper.SELECT_COLUMNS + """
                         FROM courses
                        WHERE LOWER(id) = LOWER(?)
                        """,
                statement -> statement.setString(1, courseId.trim()),
                "Unable to read course by id."
        );
    }

    /** Returns courses belonging to a skill domain. */
    public List<Course> findByDomain(String domain) {
        return CourseJdbcReader.findMany(
                "SELECT " + CourseRowMapper.SELECT_COLUMNS + """
                         FROM courses
                        WHERE LOWER(domain) = LOWER(?)
                        ORDER BY category, level, id
                        """,
                statement -> statement.setString(1, domain),
                "Unable to list courses by skill domain."
        );
    }

    /** Returns courses matching a focus and level. */
    public List<Course> findByCategoryAndLevel(String category, CourseLevel level) {
        return CourseJdbcReader.findMany(
                "SELECT " + CourseRowMapper.SELECT_COLUMNS + """
                         FROM courses
                        WHERE LOWER(category) = LOWER(?) AND level = ?
                        ORDER BY id
                        """,
                statement -> {
                    statement.setString(1, category);
                    statement.setString(2, level.name());
                },
                "Unable to list courses by category and level."
        );
    }

    /** Returns enrollments filtered by skill focus. */
    public List<Course> findByCategory(String category) {
        return CourseJdbcReader.findMany(
                "SELECT " + CourseRowMapper.SELECT_COLUMNS + """
                         FROM courses
                        WHERE LOWER(category) = LOWER(?)
                        ORDER BY id
                        """,
                statement -> statement.setString(1, category),
                "Unable to list courses by category."
        );
    }

    /** Returns every row in the table. */
    public List<Course> findAll() {
        return CourseJdbcReader.findAll(
                "SELECT " + CourseRowMapper.SELECT_COLUMNS + """
                         FROM courses
                        ORDER BY domain, category, id
                        """,
                "Unable to list all courses."
        );
    }

    /** Inserts a row into SQLite. */
    public void save(Course course) {
        String sql = """
                INSERT INTO courses (
                    id, title, description, domain, category, level, skills_taught, learning_outcome
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, course.getId());
            statement.setString(2, course.getTitle());
            statement.setString(3, course.getDescription());
            statement.setString(4, course.getDomain());
            statement.setString(5, course.getCategory());
            statement.setString(6, course.getLevel().name());
            statement.setString(7, course.getSkillsTaught());
            statement.setString(8, course.getLearningOutcome());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save course into SQLite.", exception);
        }
    }

    /** Creates and persists a new catalog course with a generated id. */
    public Course saveCourse(
            String title,
            String description,
            String category,
            CourseLevel level,
            String skillsTaught,
            String learningOutcome
    ) {
        String domain = SkillDomainCatalog.resolveDomainForSkillFocus(category);
        int focusIndex = CourseFocusIndexResolver.resolve(this, domain, category);
        String generatedId = CourseNumbering.formatWithIndex(domain, focusIndex, level);
        Course course = new Course(
                generatedId,
                title,
                description,
                domain,
                category,
                level,
                skillsTaught,
                learningOutcome
        );
        save(course);
        return course;
    }

    /** Updates a course description by id. */
    public void updateDescription(String courseId, String description) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course id is required.");
        }
        String sql = "UPDATE courses SET description = ? WHERE LOWER(id) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, description == null ? "" : description.trim());
            statement.setString(2, courseId.trim());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Selected course was not found.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update course description in SQLite.", exception);
        }
    }

    /** Deletes a course by id. */
    public boolean deleteById(String courseId) {
        String sql = "DELETE FROM courses WHERE LOWER(id) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, courseId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete course from SQLite.", exception);
        }
    }

    /** Deletes all courses under a skill focus. */
    public int deleteByCategory(String category) {
        String sql = "DELETE FROM courses WHERE LOWER(category) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete courses by category from SQLite.", exception);
        }
    }

    /** Creates beginner, intermediate, and advanced courses for a new offering. */
    public void ensureOfferingCourses(String domain, String skillFocus, String courseName) {
        new CourseOfferingProvisioner(this).ensureOfferingCourses(domain, skillFocus, courseName);
    }

    boolean existsByCategoryAndLevel(String category, CourseLevel level) {
        return CourseJdbcReader.existsByCategoryAndLevel(category, level);
    }
}
