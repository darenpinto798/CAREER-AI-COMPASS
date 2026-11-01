package com.careercompass.model;

/**
 * Represents a skill-aligned course recommendation from courses.csv.
 */
public class CourseRecommendation {

    private final String courseId;
    private final String courseName;
    private final String provider;
    private final String careerTrack;
    private final String skill;
    private final String level; // Beginner, Intermediate, Advanced
    private final String description;
    private final String officialUrl;

    public CourseRecommendation(String courseId, String courseName, String provider,
                                String careerTrack, String skill, String level,
                                String description, String officialUrl) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.provider = provider;
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.level = level;
        this.description = description;
        this.officialUrl = officialUrl;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getProvider() {
        return provider;
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public String getLevel() {
        return level;
    }

    public String getDescription() {
        return description;
    }

    public String getOfficialUrl() {
        return officialUrl;
    }
}
