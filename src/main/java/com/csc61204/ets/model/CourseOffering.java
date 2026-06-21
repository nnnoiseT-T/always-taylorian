package com.csc61204.ets.model;

/** Course offering. */
public class CourseOffering {

    private final String skillFocus;
    private final String domain;
    private final String lecturerEmail;
    private final String lecturerName;

    public CourseOffering(String skillFocus, String domain, String lecturerEmail, String lecturerName) {
        this.skillFocus = skillFocus;
        this.domain = domain;
        this.lecturerEmail = lecturerEmail == null ? "" : lecturerEmail;
        this.lecturerName = lecturerName == null ? "" : lecturerName;
    }

    public String getSkillFocus() {
        return skillFocus;
    }

    public String getDomain() {
        return domain;
    }

    public String getLecturerEmail() {
        return lecturerEmail;
    }

    public String getLecturerName() {
        return lecturerName;
    }
}
