package com.csc61204.ets.service;

import com.csc61204.ets.AppBranding;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.UserRepository;
import com.csc61204.ets.support.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest extends DatabaseTestSupport {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(new UserRepository(), new CategoryRepository());
    }

    @Test
    void login_withDefaultAdmin_returnsAdminUser() {
        Optional<User> user = authService.login(AppBranding.DEFAULT_ADMIN_EMAIL, "admin123");

        assertTrue(user.isPresent());
        assertAll(
                () -> assertEquals(UserRole.ADMIN, user.get().getRole()),
                () -> assertEquals(AppBranding.DEFAULT_ADMIN_EMAIL, user.get().getEmail()),
                () -> assertNotNull(user.get().getLastLoginAt())
        );
    }

    @Test
    void login_withWrongPassword_returnsEmpty() {
        assertFalse(authService.login(AppBranding.DEFAULT_ADMIN_EMAIL, "wrong").isPresent());
    }

    @Test
    void login_withUnknownEmail_returnsEmpty() {
        assertFalse(authService.login("missing@alwaystaylorian.edu", "admin123").isPresent());
    }

    @Test
    void registerAlumni_withValidData_persistsStudent() {
        String email = "new.alumni." + UUID.randomUUID() + "@taylors.edu.my";

        authService.registerAlumni("Test Alumni", email, "A12345", "secret12", "secret12");

        Optional<User> registered = authService.login(email, "secret12");
        assertTrue(registered.isPresent());
        assertAll(
                () -> assertEquals(UserRole.STUDENT, registered.get().getRole()),
                () -> assertEquals("Test Alumni", registered.get().getFullName()),
                () -> assertEquals("A12345", registered.get().getIdentifier())
        );
    }

    @Test
    void registerAlumni_withMismatchedPasswords_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.registerAlumni("Name", "a@b.com", "ID1", "secret12", "different")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "short"})
    void registerAlumni_withInvalidPassword_throws(String password) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.registerAlumni("Name", "invalid." + UUID.randomUUID() + "@b.com", "ID1", password, password)
        );
    }

    @Test
    void createLecturerAccount_withValidDomain_persistsLecturer() {
        String email = "lecturer." + UUID.randomUUID() + "@alwaystaylorian.edu";

        authService.createLecturerAccount("New Lecturer", email, SkillDomainCatalog.COMPUTING, "lecturer1");

        Optional<User> lecturer = authService.login(email, "lecturer1");
        assertTrue(lecturer.isPresent());
        assertAll(
                () -> assertEquals(UserRole.LECTURER, lecturer.get().getRole()),
                () -> assertEquals(SkillDomainCatalog.COMPUTING, lecturer.get().getCategory())
        );
    }

    @Test
    void createLecturerAccount_withInvalidDomain_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.createLecturerAccount("Name", "bad.domain." + UUID.randomUUID() + "@edu", "Invalid", "pass123")
        );
    }

    @Test
    void deleteLecturerAccount_removesLecturer() {
        String email = "delete.me." + UUID.randomUUID() + "@alwaystaylorian.edu";
        authService.createLecturerAccount("Temp Lecturer", email, SkillDomainCatalog.COMPUTING, "pass123");

        authService.deleteLecturerAccount(email, AppBranding.DEFAULT_ADMIN_EMAIL);

        assertFalse(authService.login(email, "pass123").isPresent());
    }

    @Test
    void listSkillDomains_returnsFourDomains() {
        assertEquals(4, authService.listSkillDomains().size());
    }

    @Test
    void registerAlumni_withDuplicateEmail_throws() {
        String email = "duplicate." + UUID.randomUUID() + "@taylors.edu.my";
        authService.registerAlumni("First", email, "ID1", "secret12", "secret12");

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.registerAlumni("Second", email, "ID2", "secret12", "secret12")
        );
    }

    @Test
    void deleteLecturerAccount_byNonAdmin_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.deleteLecturerAccount("reema@alwaystaylorian.edu", "0378970@sd.taylors.edu.my")
        );
    }

    @Test
    void listLecturerAccountsByDomain_returnsComputingLecturers() {
        assertFalse(authService.listLecturerAccountsByDomain(SkillDomainCatalog.COMPUTING).isEmpty());
    }

    @Test
    void listCategoryOptions_returnsSeededCategories() {
        assertFalse(authService.listCategoryOptions().isEmpty());
    }

    @Test
    void listLecturerAccounts_returnsSeededLecturers() {
        assertFalse(authService.listLecturerAccounts().isEmpty());
    }
}
