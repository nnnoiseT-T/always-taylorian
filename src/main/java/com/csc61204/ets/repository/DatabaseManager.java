package com.csc61204.ets.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** SQLite connection pool and schema migration. */
public final class DatabaseManager {

    private static final Path DATABASE_PATH = Paths.get("data", "always-taylorian.db");
    private static final String DEFAULT_DATABASE_URL = "jdbc:sqlite:" + DATABASE_PATH;
    private static volatile String jdbcUrlOverride;
    private static volatile boolean initialized;

    private DatabaseManager() {
    }

    /** Switches tests to an isolated SQLite database file. */
    public static void useInMemoryDatabaseForTests() {
        synchronized (DatabaseManager.class) {
            try {
                Path testDatabase = Files.createTempFile("ets-test-", ".db");
                testDatabase.toFile().deleteOnExit();
                jdbcUrlOverride = "jdbc:sqlite:" + testDatabase.toAbsolutePath();
                initialized = false;
            } catch (IOException exception) {
                throw new IllegalStateException("Unable to create test database file.", exception);
            }
        }
    }

    private static String resolveJdbcUrl() {
        return jdbcUrlOverride == null ? DEFAULT_DATABASE_URL : jdbcUrlOverride;
    }

    /** Returns a JDBC connection to the SQLite database. */
    public static Connection getConnection() throws SQLException {
        ensureInitialized();
        return DriverManager.getConnection(resolveJdbcUrl());
    }

    private static void ensureInitialized() {
        if (initialized) {
            return;
        }

        synchronized (DatabaseManager.class) {
            if (initialized) {
                return;
            }

            try {
                Files.createDirectories(DATABASE_PATH.getParent());
                Class.forName("org.sqlite.JDBC");
            } catch (Exception exception) {
                throw new IllegalStateException("Unable to initialize SQLite driver or data directory.", exception);
            }

            try (Connection connection = DriverManager.getConnection(resolveJdbcUrl());
                 Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS users (
                            user_id TEXT PRIMARY KEY,
                            role TEXT NOT NULL,
                            full_name TEXT NOT NULL,
                            email TEXT NOT NULL UNIQUE,
                            identifier TEXT NOT NULL,
                            category TEXT NOT NULL,
                            password_hash TEXT NOT NULL,
                            last_login_at TEXT
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS categories (
                            name TEXT PRIMARY KEY,
                            domain TEXT NOT NULL DEFAULT '',
                            lecturer_email TEXT NOT NULL DEFAULT ''
                        )
                        """);
                migrateCategoriesMetadata(statement);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS courses (
                            id TEXT PRIMARY KEY,
                            title TEXT NOT NULL,
                            description TEXT NOT NULL DEFAULT '',
                            domain TEXT NOT NULL DEFAULT '',
                            category TEXT NOT NULL,
                            level TEXT NOT NULL,
                            skills_taught TEXT NOT NULL DEFAULT '',
                            learning_outcome TEXT NOT NULL DEFAULT ''
                        )
                        """);
                migrateCoursesDomainColumn(statement);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS course_enrollments (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            alumni_email TEXT NOT NULL,
                            course_id TEXT NOT NULL,
                            course_title TEXT NOT NULL,
                            category TEXT NOT NULL,
                            level TEXT NOT NULL,
                            status TEXT NOT NULL,
                            milestone_message TEXT NOT NULL,
                            recommendation_details TEXT NOT NULL,
                            enrolled_at TEXT NOT NULL
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS learning_support_entries (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            category TEXT NOT NULL,
                            entry TEXT NOT NULL,
                            created_at TEXT NOT NULL
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS course_learning_materials (
                            category TEXT NOT NULL,
                            level TEXT NOT NULL,
                            materials TEXT NOT NULL DEFAULT '',
                            updated_at TEXT NOT NULL,
                            PRIMARY KEY (category, level)
                        )
                        """);
            } catch (SQLException exception) {
                throw new IllegalStateException("Unable to initialize SQLite schema.", exception);
            }

            initialized = true;
        }
    }

    private static void migrateCategoriesMetadata(Statement statement) throws SQLException {
        try {
            statement.execute("ALTER TABLE categories ADD COLUMN domain TEXT NOT NULL DEFAULT ''");
        } catch (SQLException exception) {
            if (!exception.getMessage().contains("duplicate column")) {
                throw exception;
            }
        }
        try {
            statement.execute("ALTER TABLE categories ADD COLUMN lecturer_email TEXT NOT NULL DEFAULT ''");
        } catch (SQLException exception) {
            if (!exception.getMessage().contains("duplicate column")) {
                throw exception;
            }
        }
    }

    private static void migrateCoursesDomainColumn(Statement statement) throws SQLException {
        try {
            statement.execute("ALTER TABLE courses ADD COLUMN domain TEXT NOT NULL DEFAULT ''");
        } catch (SQLException exception) {
            if (!exception.getMessage().contains("duplicate column")) {
                throw exception;
            }
        }
    }
}
