package com.csc61204.ets.repository;

import com.csc61204.ets.model.CourseEnrollment;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.EnrollmentStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Course enrollment repository. */
public class CourseEnrollmentRepository {

    private static final String SELECT_COLUMNS = """
            id, alumni_email, course_id, course_title, category, level, status,
            milestone_message, recommendation_details, enrolled_at
            """;

    /** Inserts a row into SQLite. */
    public long save(CourseEnrollment enrollment) {
        String sql = """
                INSERT INTO course_enrollments (
                    alumni_email, course_id, course_title, category, level, status,
                    milestone_message, recommendation_details, enrolled_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, enrollment.getAlumniEmail());
            statement.setString(2, enrollment.getCourseId());
            statement.setString(3, enrollment.getCourseTitle());
            statement.setString(4, enrollment.getCategory());
            statement.setString(5, enrollment.getLevel().name());
            statement.setString(6, enrollment.getStatus().name());
            statement.setString(7, enrollment.getMilestoneMessage());
            statement.setString(8, enrollment.getRecommendationDetails());
            statement.setString(9, enrollment.getEnrolledAt().toString());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }
            }
            throw new IllegalStateException("Unable to read generated enrollment id.");
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save course enrollment into SQLite.", exception);
        }
    }

    /** Updates an existing row in SQLite. */
    public void update(CourseEnrollment enrollment) {
        String sql = """
                UPDATE course_enrollments
                SET status = ?, milestone_message = ?, recommendation_details = ?, enrolled_at = ?
                WHERE id = ?
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, enrollment.getStatus().name());
            statement.setString(2, enrollment.getMilestoneMessage());
            statement.setString(3, enrollment.getRecommendationDetails());
            statement.setString(4, enrollment.getEnrolledAt().toString());
            statement.setLong(5, enrollment.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update course enrollment in SQLite.", exception);
        }
    }

    /** Checks whether the alumni already enrolled in or completed a course. */
    public boolean hasEnrollmentForCourse(String alumniEmail, String courseId) {
        String sql = """
                SELECT COUNT(*) AS total
                FROM course_enrollments
                WHERE LOWER(alumni_email) = LOWER(?)
                  AND LOWER(course_id) = LOWER(?)
                  AND status IN ('REGISTERED', 'COMPLETED')
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alumniEmail);
            statement.setString(2, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt("total") > 0;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to check existing course enrollment.", exception);
        }
    }

    /** Finds a record by primary key. */
    public Optional<CourseEnrollment> findById(long id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM course_enrollments WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapEnrollment(resultSet));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read course enrollment by id.", exception);
        }
    }

    /** Returns enrollments for an alumni, newest first. */
    public List<CourseEnrollment> findByAlumniEmail(String alumniEmail) {
        String sql = "SELECT " + SELECT_COLUMNS + """
                 FROM course_enrollments
                WHERE LOWER(alumni_email) = LOWER(?)
                ORDER BY enrolled_at DESC
                """;
        return queryEnrollments(sql, alumniEmail);
    }

    /** Returns active registrations for an alumni. */
    public List<CourseEnrollment> findRegisteredByAlumniEmail(String alumniEmail) {
        String sql = "SELECT " + SELECT_COLUMNS + """
                 FROM course_enrollments
                WHERE LOWER(alumni_email) = LOWER(?) AND status = 'REGISTERED'
                ORDER BY enrolled_at DESC
                """;
        return queryEnrollments(sql, alumniEmail);
    }

    /** Returns enrollments filtered by skill focus. */
    public List<CourseEnrollment> findByCategory(String category) {
        String sql = "SELECT " + SELECT_COLUMNS + """
                 FROM course_enrollments
                WHERE LOWER(category) = LOWER(?)
                ORDER BY enrolled_at DESC
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            try (ResultSet resultSet = statement.executeQuery()) {
                java.util.ArrayList<CourseEnrollment> enrollments = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    enrollments.add(mapEnrollment(resultSet));
                }
                return enrollments;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read enrollments by category from SQLite.", exception);
        }
    }

    /** Counts completed courses for an alumni. */
    public int countCompletedByAlumniEmail(String alumniEmail) {
        String sql = """
                SELECT COUNT(*) AS total
                FROM course_enrollments
                WHERE LOWER(alumni_email) = LOWER(?) AND status = 'COMPLETED'
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alumniEmail);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("total") : 0;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count completed enrollments.", exception);
        }
    }

    /** Deletes all enrollments for an alumni. */
    public int deleteByAlumniEmail(String alumniEmail) {
        String sql = "DELETE FROM course_enrollments WHERE LOWER(alumni_email) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alumniEmail);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete alumni enrollments from SQLite.", exception);
        }
    }

    /** Deletes all courses under a skill focus. */
    public int deleteByCategory(String category) {
        String sql = "DELETE FROM course_enrollments WHERE LOWER(category) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete enrollments by category from SQLite.", exception);
        }
    }

    private List<CourseEnrollment> queryEnrollments(String sql, String alumniEmail) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alumniEmail);
            try (ResultSet resultSet = statement.executeQuery()) {
                java.util.ArrayList<CourseEnrollment> enrollments = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    enrollments.add(mapEnrollment(resultSet));
                }
                return enrollments;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read course enrollments from SQLite.", exception);
        }
    }

    private CourseEnrollment mapEnrollment(ResultSet resultSet) throws SQLException {
        return new CourseEnrollment(
                resultSet.getLong("id"),
                resultSet.getString("alumni_email"),
                resultSet.getString("course_id"),
                resultSet.getString("course_title"),
                resultSet.getString("category"),
                CourseLevel.valueOf(resultSet.getString("level")),
                EnrollmentStatus.valueOf(resultSet.getString("status")),
                resultSet.getString("milestone_message"),
                resultSet.getString("recommendation_details"),
                LocalDateTime.parse(resultSet.getString("enrolled_at"))
        );
    }
}
