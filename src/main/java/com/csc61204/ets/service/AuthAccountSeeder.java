package com.csc61204.ets.service;

import com.csc61204.ets.AppBranding;
import com.csc61204.ets.model.SkillDomainCatalog;
import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;
import com.csc61204.ets.repository.CategoryRepository;
import com.csc61204.ets.repository.UserRepository;

import java.util.List;
import java.util.function.Function;

/** Seeds default admin, demo lecturers, and sample alumni accounts. */
final class AuthAccountSeeder {

    private static final String DEFAULT_ADMIN_NAME = "System Admin";
    private static final String DEFAULT_ADMIN_EMAIL = AppBranding.DEFAULT_ADMIN_EMAIL;
    private static final String DEFAULT_ADMIN_ID = "ADMIN-001";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";
    private static final String DEFAULT_ADMIN_CATEGORY = "SYSTEM";
    private static final String STUDENT_CATEGORY_PLACEHOLDER = "N/A";

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final Function<String, String> passwordHasher;

    AuthAccountSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            Function<String, String> passwordHasher
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordHasher = passwordHasher;
    }

    void seedAll() {
        seedDefaultAdmin();
        seedDemoAccounts();
    }

    private void seedDefaultAdmin() {
        if (userRepository.findByEmail(DEFAULT_ADMIN_EMAIL).isPresent()) {
            return;
        }
        userRepository.save(new User(
                UserRole.ADMIN,
                DEFAULT_ADMIN_NAME,
                DEFAULT_ADMIN_EMAIL,
                DEFAULT_ADMIN_ID,
                DEFAULT_ADMIN_CATEGORY,
                passwordHasher.apply(DEFAULT_ADMIN_PASSWORD)
        ));
    }

    private void seedDemoAccounts() {
        seedDefaultLecturers();
        migrateLegacyLecturers();
        seedAccountIfMissing(
                UserRole.STUDENT,
                "LIU CHENGYONG",
                "0378970@sd.taylors.edu.my",
                "0378970",
                STUDENT_CATEGORY_PLACEHOLDER,
                "student123"
        );
    }

    private void seedDefaultLecturers() {
        for (LecturerSeed lecturer : defaultLecturers()) {
            seedAccountIfMissing(
                    UserRole.LECTURER,
                    lecturer.fullName(),
                    lecturer.email(),
                    lecturer.staffId(),
                    lecturer.courseCategory(),
                    lecturer.password()
            );
        }
    }

    private List<LecturerSeed> defaultLecturers() {
        return List.of(
                new LecturerSeed("REEMA THABIT", "reema@alwaystaylorian.edu", "LEC-001", "Software Construction", "reema123"),
                new LecturerSeed("SITI HAJAR KHAIRUDDIN", "siti.hajar@alwaystaylorian.edu", "LEC-002", "Web Development Technologies", "siti123"),
                new LecturerSeed("ABDUL HADI MOHAMAD", "abdul.hadi@alwaystaylorian.edu", "LEC-003", "Software Testing", "hadi123"),
                new LecturerSeed("NORAINI ZAINAL", "noraini@alwaystaylorian.edu", "LEC-004", "Data Analytics", "noraini123"),
                new LecturerSeed("RAJESH KUMAR", "rajesh@alwaystaylorian.edu", "LEC-005", "Cybersecurity", "rajesh123"),
                new LecturerSeed("SARAH LIM", "sarah.lim@alwaystaylorian.edu", "LEC-006", "Project Management & Leadership", "sarah123"),
                new LecturerSeed("MICHELLE TAN", "michelle.tan@alwaystaylorian.edu", "LEC-007", "Professional Communication", "michelle123"),
                new LecturerSeed("AHMAD FAISAL", "ahmad.faisal@alwaystaylorian.edu", "LEC-008", "Social Research Methods", "faisal123"),
                new LecturerSeed("LIM MEI LING", "lim.meiling@alwaystaylorian.edu", "LEC-009", "Behaviour & Society", "meiling123"),
                new LecturerSeed("DR. WONG MEI LING", "wong@alwaystaylorian.edu", "LEC-010", "Scientific Literacy", "wong123"),
                new LecturerSeed("DR. ARIF HASSAN", "arif@alwaystaylorian.edu", "LEC-011", "Environment & Sustainability", "arif123"),
                new LecturerSeed("JASON ONG", "jason.ong@alwaystaylorian.edu", "LEC-012", "Career Development & Networking", "jason123"),
                new LecturerSeed("PRIYA NAIR", "priya@alwaystaylorian.edu", "LEC-013", "Innovation & Entrepreneurship", "priya123"),
                new LecturerSeed("DR. HELEN CHUA", "helen.chua@alwaystaylorian.edu", "LEC-014", "Economics & Public Policy", "helen123"),
                new LecturerSeed("AMIRAH ZAKARIA", "amirah@alwaystaylorian.edu", "LEC-015", "Cultural Studies & Diversity", "amirah123"),
                new LecturerSeed("DR. KEVIN LEE", "kevin.lee@alwaystaylorian.edu", "LEC-016", "Physics in Everyday Life", "kevin123"),
                new LecturerSeed("DR. SUNITA DEVI", "sunita@alwaystaylorian.edu", "LEC-017", "Life Sciences for Professionals", "sunita123")
        );
    }

    private record LecturerSeed(
            String fullName,
            String email,
            String staffId,
            String courseCategory,
            String password
    ) {
    }

    private void seedAccountIfMissing(
            UserRole role,
            String fullName,
            String email,
            String identifier,
            String category,
            String plainPassword
    ) {
        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }
        userRepository.save(new User(
                role,
                fullName,
                email.toLowerCase(),
                identifier,
                category,
                passwordHasher.apply(plainPassword)
        ));
    }

    private void migrateLegacyLecturers() {
        for (User lecturer : userRepository.findByRole(UserRole.LECTURER)) {
            String currentCategory = lecturer.getCategory();
            boolean isDomain = SkillDomainCatalog.listDomains().stream()
                    .anyMatch(domain -> domain.equalsIgnoreCase(currentCategory));
            if (isDomain) {
                continue;
            }
            String domain = SkillDomainCatalog.resolveDomainForSkillFocus(currentCategory);
            categoryRepository.updateOffering(currentCategory, domain, lecturer.getEmail());
            userRepository.updateCategory(lecturer.getEmail(), domain);
        }
    }
}
