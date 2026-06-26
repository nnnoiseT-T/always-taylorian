package com.csc61204.ets.repository;

import com.csc61204.ets.model.Course;
import com.csc61204.ets.model.CourseNumbering;

import java.util.List;

/** Resolves catalog focus indices when creating new courses. */
final class CourseFocusIndexResolver {

    private CourseFocusIndexResolver() {
    }

    static int resolve(CourseRepository courseRepository, String domain, String category) {
        List<Course> existing = courseRepository.findByCategory(category);
        if (!existing.isEmpty()) {
            Course sample = existing.get(0);
            int parsed = CourseNumbering.parseFocusIndex(sample.getId());
            if (parsed > 0) {
                return parsed;
            }
            try {
                return CourseNumbering.focusIndex(domain, category);
            } catch (IllegalArgumentException ignored) {
                return CourseNumbering.nextFocusIndex(domain, courseRepository.findByDomain(domain));
            }
        }
        try {
            return CourseNumbering.focusIndex(domain, category);
        } catch (IllegalArgumentException ignored) {
            return CourseNumbering.nextFocusIndex(domain, courseRepository.findByDomain(domain));
        }
    }
}
