package com.csc61204.ets.service;

import com.csc61204.ets.model.CourseOffering;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.CourseEnrollmentRepository;
import com.csc61204.ets.repository.CourseRepository;
import com.csc61204.ets.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/** Admin workflows for offerings, lecturers, and catalog cleanup. */
public class AdminCatalogService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CategoryContentService categoryContentService;

    public AdminCatalogService(
            CategoryRepository categoryRepository,
            CourseRepository courseRepository,
            CourseEnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            CategoryContentService categoryContentService
    ) {
        this.categoryRepository = categoryRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.categoryContentService = categoryContentService;
    }

    /** Returns all skill offerings with lecturer assignment metadata. */
    public List<CourseOffering> listCourseOfferings() {
        return categoryRepository.findAllOfferings();
    }

    /** Returns lecturers assigned to a skill domain. */
    public List<User> listLecturersByDomain(String domain) {
        return userRepository.findLecturersByDomain(domain);
    }

    /** Adds a skill focus, provisions three levels, and assigns a lecturer. */
    public void createCourseOffering(String domain, String courseName, String lecturerEmail) {
        validateRequired(domain, "Skill domain is required.");
        validateRequired(courseName, "Course name is required.");
        validateRequired(lecturerEmail, "Lecturer is required.");
        validateDomain(domain);

        String normalizedName = courseName.trim();
        if (categoryRepository.exists(normalizedName)) {
            throw new IllegalArgumentException("A course with this name already exists.");
        }

        User lecturer = userRepository.findByEmail(lecturerEmail.trim())
                .orElseThrow(() -> new IllegalArgumentException("Selected lecturer was not found."));
        if (lecturer.getRole() != UserRole.LECTURER) {
            throw new IllegalArgumentException("Selected account is not a lecturer.");
        }
        if (!lecturer.getCategory().equalsIgnoreCase(domain.trim())) {
            throw new IllegalArgumentException("Selected lecturer does not belong to " + domain + ".");
        }

        categoryRepository.addCategory(normalizedName, domain.trim(), lecturer.getEmail());
        courseRepository.ensureOfferingCourses(domain.trim(), normalizedName, normalizedName);
        categoryContentService.ensureCategoryScope(normalizedName);
    }

    /** Resolves the lecturer display name for a skill focus. */
    public Optional<String> findLecturerNameForSkillFocus(String skillFocus) {
        return categoryRepository.findLecturerEmailForSkillFocus(skillFocus)
                .flatMap(email -> userRepository.findByEmail(email).map(User::getFullName));
    }

    /** Returns skill focuses managed by a lecturer. */
    public List<String> listAssignedSkillFocuses(String lecturerEmail) {
        return categoryRepository.findSkillFocusesForLecturer(lecturerEmail);
    }

    /** Removes a skill focus together with its courses and enrollments. */
    public void deleteCourseOffering(String skillFocus) {
        validateRequired(skillFocus, "Please select a course to delete.");
        String normalizedName = skillFocus.trim();
        if (!categoryRepository.exists(normalizedName)) {
            throw new IllegalArgumentException("Selected course was not found.");
        }
        enrollmentRepository.deleteByCategory(normalizedName);
        courseRepository.deleteByCategory(normalizedName);
        boolean removed = categoryRepository.deleteByName(normalizedName);
        if (!removed) {
            throw new IllegalArgumentException("Selected course was not found.");
        }
    }

    private void validateDomain(String domain) {
        boolean valid = SkillDomainCatalog.listDomains().stream()
                .anyMatch(item -> item.equalsIgnoreCase(domain.trim()));
        if (!valid) {
            throw new IllegalArgumentException("Selected skill domain is not valid.");
        }
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
