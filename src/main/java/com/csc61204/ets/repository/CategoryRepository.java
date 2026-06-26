package com.csc61204.ets.repository;

import com.csc61204.ets.model.CourseOffering;
import com.csc61204.ets.model.SkillDomainCatalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** SQLite access for skill offerings and lecturer assignments. */
public class CategoryRepository {

    public CategoryRepository() {
        seedDefaultCategories();
    }

    /** Returns every row in the table. */
    public List<String> findAll() {
        String sql = "SELECT name FROM categories ORDER BY name";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            java.util.ArrayList<String> categories = new java.util.ArrayList<>();
            while (resultSet.next()) {
                categories.add(resultSet.getString("name"));
            }
            return categories;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read categories from SQLite.", exception);
        }
    }

    /** Returns skill offerings with lecturer assignment metadata. */
    public List<CourseOffering> findAllOfferings() {
        String sql = """
                SELECT c.name, c.domain, c.lecturer_email, COALESCE(u.full_name, '') AS lecturer_name
                FROM categories c
                LEFT JOIN users u ON LOWER(u.email) = LOWER(c.lecturer_email)
                ORDER BY c.domain, c.name
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            java.util.ArrayList<CourseOffering> offerings = new java.util.ArrayList<>();
            while (resultSet.next()) {
                offerings.add(new CourseOffering(
                        resultSet.getString("name"),
                        resultSet.getString("domain"),
                        resultSet.getString("lecturer_email"),
                        resultSet.getString("lecturer_name")
                ));
            }
            return offerings;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read course offerings from SQLite.", exception);
        }
    }

    /** Returns offerings within a skill domain. */
    public List<CourseOffering> findOfferingsByDomain(String domain) {
        return findAllOfferings().stream()
                .filter(offering -> offering.getDomain().equalsIgnoreCase(domain))
                .toList();
    }

    public List<String> findSkillFocusesForLecturer(String lecturerEmail) {
        String sql = """
                SELECT name
                FROM categories
                WHERE LOWER(lecturer_email) = LOWER(?)
                ORDER BY name
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, lecturerEmail);
            try (ResultSet resultSet = statement.executeQuery()) {
                java.util.ArrayList<String> focuses = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    focuses.add(resultSet.getString("name"));
                }
                return focuses;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read lecturer course assignments.", exception);
        }
    }

    public Optional<String> findLecturerEmailForSkillFocus(String skillFocus) {
        String sql = """
                SELECT lecturer_email
                FROM categories
                WHERE LOWER(name) = LOWER(?)
                LIMIT 1
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, skillFocus);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                String lecturerEmail = resultSet.getString("lecturer_email");
                return lecturerEmail == null || lecturerEmail.isBlank()
                        ? Optional.empty()
                        : Optional.of(lecturerEmail);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read lecturer assignment for course.", exception);
        }
    }

    public Optional<String> findDomainForSkillFocus(String skillFocus) {
        String sql = """
                SELECT domain
                FROM categories
                WHERE LOWER(name) = LOWER(?)
                LIMIT 1
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, skillFocus);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.ofNullable(resultSet.getString("domain")).filter(value -> !value.isBlank());
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to read domain for course.", exception);
        }
    }

    /** Adds a skill focus to the catalog. */
    public void addCategory(String category, String domain, String lecturerEmail) {
        String sql = """
                INSERT INTO categories (name, domain, lecturer_email)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, domain == null ? "" : domain);
            statement.setString(3, lecturerEmail == null ? "" : lecturerEmail.toLowerCase());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to add category into SQLite.", exception);
        }
    }

    /** Updates domain and lecturer assignment for a skill focus. */
    public void updateOffering(String skillFocus, String domain, String lecturerEmail) {
        String sql = """
                UPDATE categories
                SET domain = ?, lecturer_email = ?
                WHERE LOWER(name) = LOWER(?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, domain);
            statement.setString(2, lecturerEmail == null ? "" : lecturerEmail.toLowerCase());
            statement.setString(3, skillFocus);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Selected course was not found.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update course offering.", exception);
        }
    }

    /** Returns whether a skill focus exists in the catalog. */
    public boolean exists(String category) {
        String sql = "SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?) LIMIT 1";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to check category existence.", exception);
        }
    }

    /** Deletes a skill focus from the catalog. */
    public boolean deleteByName(String category) {
        String sql = "DELETE FROM categories WHERE LOWER(name) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete category from SQLite.", exception);
        }
    }

    private void seedDefaultCategories() {
        List<String> defaultCategories = List.of(
                "Software Construction",
                "Web Development Technologies",
                "Software Testing",
                "Data Analytics",
                "Cybersecurity",
                "Project Management & Leadership",
                "Professional Communication",
                "Career Development & Networking",
                "Innovation & Entrepreneurship",
                "Social Research Methods",
                "Behaviour & Society",
                "Economics & Public Policy",
                "Cultural Studies & Diversity",
                "Scientific Literacy",
                "Environment & Sustainability",
                "Physics in Everyday Life",
                "Life Sciences for Professionals"
        );
        for (String category : defaultCategories) {
            if (!exists(category)) {
                String domain = SkillDomainCatalog.resolveDomainForSkillFocus(category);
                addCategory(category, domain, "");
            }
        }
    }
}
