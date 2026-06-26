package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Maps SQLite course rows to domain objects. */
final class CourseRowMapper {

    static final String SELECT_COLUMNS = """
            id, title, description, domain, category, level, skills_taught, learning_outcome
            """;

    private CourseRowMapper() {
    }

    static Course mapCourse(ResultSet resultSet) throws SQLException {
        return new Course(
                resultSet.getString("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("domain"),
                resultSet.getString("category"),
                CourseLevel.valueOf(resultSet.getString("level")),
                resultSet.getString("skills_taught"),
                resultSet.getString("learning_outcome")
        );
    }
}
