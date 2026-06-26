package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseLevel;
import com.csc61204.ets.model.CourseNumbering;

/** Creates beginner/intermediate/advanced courses for new skill offerings. */
final class CourseOfferingProvisioner {

    private final CourseRepository courseRepository;

    CourseOfferingProvisioner(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    void ensureOfferingCourses(String domain, String skillFocus, String courseName) {
        if (courseRepository.existsByCategoryAndLevel(skillFocus, CourseLevel.BEGINNER)) {
            return;
        }
        int focusIndex = CourseFocusIndexResolver.resolve(courseRepository, domain, skillFocus);
        String normalizedName = courseName == null || courseName.isBlank() ? skillFocus : courseName.trim();
        courseRepository.save(buildOfferingCourse(domain, skillFocus, focusIndex, CourseLevel.BEGINNER, normalizedName));
        courseRepository.save(buildOfferingCourse(domain, skillFocus, focusIndex, CourseLevel.INTERMEDIATE, normalizedName));
        courseRepository.save(buildOfferingCourse(domain, skillFocus, focusIndex, CourseLevel.ADVANCED, normalizedName));
    }

    private Course buildOfferingCourse(
            String domain,
            String skillFocus,
            int focusIndex,
            CourseLevel level,
            String normalizedName
    ) {
        String id = CourseNumbering.formatWithIndex(CourseNumbering.domainCode(domain), focusIndex, level);
        return new Course(
                id,
                normalizedName + " (" + level.displayName() + ")",
                level.displayName() + " continuing education module for " + normalizedName + ".",
                domain,
                skillFocus,
                level,
                normalizedName + " skills",
                "Apply " + level.displayName().toLowerCase() + " " + normalizedName + " skills in professional practice."
        );
    }
}
