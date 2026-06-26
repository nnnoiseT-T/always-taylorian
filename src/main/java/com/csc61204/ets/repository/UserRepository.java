package com.csc61204.ets.repository;

import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** SQLite access for user accounts and role-based queries. */
public class UserRepository {

    /** Inserts a row into SQLite. */
    public void save(User user) {
        String sql = """
                INSERT INTO users (
                    user_id, role, full_name, email, identifier, category, password_hash, last_login_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUserId());
            statement.setString(2, user.getRole().name());
            statement.setString(3, user.getFullName());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getIdentifier());
            statement.setString(6, user.getCategory());
            statement.setString(7, user.getPasswordHash());
            if (user.getLastLoginAt() == null) {
                statement.setNull(8, Types.VARCHAR);
            } else {
                statement.setString(8, user.getLastLoginAt().toString());
            }
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save user into SQLite.", exception);
        }
    }

    /** Finds a user by email address. */
    public Optional<User> findByEmail(String email) {
        String sql = """
                SELECT user_id, role, full_name, email, identifier, category, password_hash, last_login_at
                FROM users
                WHERE LOWER(email) = LOWER(?)
                LIMIT 1
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapUser(resultSet));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to find user by email.", exception);
        }
    }

    /** Returns users with the given role. */
    public List<User> findByRole(UserRole role) {
        String sql = """
                SELECT user_id, role, full_name, email, identifier, category, password_hash, last_login_at
                FROM users
                WHERE role = ?
                ORDER BY full_name
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                java.util.ArrayList<User> users = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
                return users;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to list users by role.", exception);
        }
    }

    public List<User> findLecturersByCategory(String category) {
        return findByRoleAndCategory(UserRole.LECTURER, category);
    }

    /** Returns lecturers assigned to a skill domain. */
    public List<User> findLecturersByDomain(String domain) {
        return findByRoleAndCategory(UserRole.LECTURER, domain);
    }

    public List<User> findByRoleAndCategory(UserRole role, String category) {
        String sql = """
                SELECT user_id, role, full_name, email, identifier, category, password_hash, last_login_at
                FROM users
                WHERE role = ? AND LOWER(category) = LOWER(?)
                ORDER BY full_name
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            statement.setString(2, category);
            try (ResultSet resultSet = statement.executeQuery()) {
                java.util.ArrayList<User> users = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
                return users;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to list users by role and category.", exception);
        }
    }

    /** Returns all alumni student accounts. */
    public List<User> findStudents() {
        return findByRole(UserRole.STUDENT);
    }

    /** Deletes a user by email. */
    public boolean deleteByEmail(String email) {
        String sql = "DELETE FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete user by email.", exception);
        }
    }

    /** Updates the category or domain stored on a user. */
    public void updateCategory(String email, String category) {
        String sql = "UPDATE users SET category = ? WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category);
            statement.setString(2, email);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update user category.", exception);
        }
    }

    /** Persists the latest login timestamp. */
    public void updateLastLogin(String email, LocalDateTime lastLoginAt) {
        String sql = "UPDATE users SET last_login_at = ? WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (lastLoginAt == null) {
                statement.setNull(1, Types.VARCHAR);
            } else {
                statement.setString(1, lastLoginAt.toString());
            }
            statement.setString(2, email);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update last login time.", exception);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User(
                resultSet.getString("user_id"),
                UserRole.valueOf(resultSet.getString("role")),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("identifier"),
                resultSet.getString("category"),
                resultSet.getString("password_hash")
        );

        String lastLoginAt = resultSet.getString("last_login_at");
        if (lastLoginAt != null && !lastLoginAt.isBlank()) {
            user.setLastLoginAt(LocalDateTime.parse(lastLoginAt));
        }
        return user;
    }
}
