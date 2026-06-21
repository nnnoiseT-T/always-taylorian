package com.csc61204.ets.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Authenticated user account model. */
public class User {

    private final String userId;
    private final UserRole role;
    private final String fullName;
    private final String email;
    private final String identifier;
    private final String category;
    private String passwordHash;
    private LocalDateTime lastLoginAt;

    public User(UserRole role, String fullName, String email, String identifier, String category, String passwordHash) {
        this(UUID.randomUUID().toString(), role, fullName, email, identifier, category, passwordHash);
    }

    public User(
            String userId,
            UserRole role,
            String fullName,
            String email,
            String identifier,
            String category,
            String passwordHash
    ) {
        this.userId = userId;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.identifier = identifier;
        this.category = category;
        this.passwordHash = passwordHash;
    }

    public String getUserId() {
        return userId;
    }

    public UserRole getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getCategory() {
        return category;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}
