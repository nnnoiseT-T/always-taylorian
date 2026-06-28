package com.csc61204.ets.service;

import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/** Authentication, registration, and demo account seeding. */
public class AuthService {

    private static final String STUDENT_CATEGORY_PLACEHOLDER = "N/A";

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public AuthService(UserRepository userRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        new AuthAccountSeeder(userRepository, categoryRepository, this::hashPassword).seedAll();
    }

    /** Authenticates a user with email and password; updates last login on success. */
    public Optional<User> login(String email, String plainPassword) {
        Optional<User> userOptional = userRepository.findByEmail(email.trim());
        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();
        if (!hashPassword(plainPassword).equals(user.getPasswordHash())) {
            return Optional.empty();
        }

        LocalDateTime loginTime = LocalDateTime.now();
        user.setLastLoginAt(loginTime);
        userRepository.updateLastLogin(user.getEmail(), loginTime);
        return Optional.of(user);
    }

    /** Registers a new alumni account after validating passwords and uniqueness. */
    public void registerAlumni(String fullName, String email, String alumniId, String password, String confirmPassword) {
        validateRequired(fullName, "Full name is required.");
        validateRequired(email, "Email is required.");
        validateRequired(alumniId, "Alumni ID is required.");
        validateRequired(password, "Password is required.");
        validateRequired(confirmPassword, "Confirm password is required.");

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Password and Confirm Password do not match.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (userRepository.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("Email already exists. Please use another email.");
        }

        User student = new User(
                UserRole.STUDENT,
                fullName.trim(),
                email.trim().toLowerCase(),
                alumniId.trim(),
                STUDENT_CATEGORY_PLACEHOLDER,
                hashPassword(password)
        );
        userRepository.save(student);
    }

    /** Creates a lecturer account assigned to a skill domain. */
    public void createLecturerAccount(String fullName, String email, String domain, String password) {
        validateRequired(fullName, "Lecturer name is required.");
        validateRequired(email, "Lecturer account is required.");
        validateRequired(domain, "Skill domain is required.");
        validateRequired(password, "Temporary password is required.");

        if (password.length() < 6) {
            throw new IllegalArgumentException("Temporary password must contain at least 6 characters.");
        }
        if (userRepository.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("Email already exists.");
        }
        validateDomain(domain);

        String staffId = generateStaffId(email);
        User lecturer = new User(
                UserRole.LECTURER,
                fullName.trim(),
                email.trim().toLowerCase(),
                staffId,
                domain.trim(),
                hashPassword(password)
        );
        userRepository.save(lecturer);
    }

    /** Removes a lecturer account; admin-only. */
    public void deleteLecturerAccount(String email, String currentAdminEmail) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Please select a lecturer account to delete.");
        }
        User currentAdmin = userRepository.findByEmail(currentAdminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Current admin account not found."));
        if (currentAdmin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Only admin can delete lecturer accounts.");
        }

        User targetLecturer = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Selected lecturer account was not found."));
        if (targetLecturer.getRole() != UserRole.LECTURER) {
            throw new IllegalArgumentException("Selected account is not a lecturer account.");
        }
        if (email.equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException("You cannot delete your currently logged-in admin account.");
        }

        boolean removed = userRepository.deleteByEmail(email);
        if (!removed) {
            throw new IllegalArgumentException("Selected lecturer account was not found.");
        }
    }

    /** Returns all lecturer accounts. */
    public List<User> listLecturerAccounts() {
        return userRepository.findByRole(UserRole.LECTURER);
    }

    /** Returns the four lifelong-learning skill domains. */
    public List<String> listSkillDomains() {
        return SkillDomainCatalog.listDomains();
    }

    /** Returns lecturers filtered by skill domain. */
    public List<User> listLecturerAccountsByDomain(String domain) {
        return userRepository.findLecturersByDomain(domain);
    }

    /** Returns all skill focus names from the catalog. */
    public List<String> listCategoryOptions() {
        return categoryRepository.findAll();
    }

    /** Returns the number of registered student accounts. */
    public int countRegisteredAlumni() {
        return userRepository.findStudents().size();
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private String generateStaffId(String email) {
        String localPart = email.trim().toLowerCase().split("@")[0];
        String normalized = localPart.replaceAll("[^a-z0-9]", "").toUpperCase();
        if (normalized.isBlank()) {
            normalized = "LECTURER";
        }
        return "LEC-" + normalized.substring(0, Math.min(8, normalized.length()));
    }

    private void validateDomain(String domain) {
        boolean valid = listSkillDomains().stream()
                .anyMatch(item -> item.equalsIgnoreCase(domain.trim()));
        if (!valid) {
            throw new IllegalArgumentException("Selected skill domain is not valid.");
        }
    }

    private String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable.", exception);
        }
    }
}
