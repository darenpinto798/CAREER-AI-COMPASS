package com.careercompass.model;

/**
 * Model class representing a Student profile.
 */
public class Student {
    private String name;
    private String educationLevel;
    private String targetCareer;
    private String targetYear;

    public Student() {
        this.name = "Alex Morgan";
        this.educationLevel = "Undergraduate (B.S. Computer Science)";
        this.targetCareer = "Software Engineer";
        this.targetYear = "2026";
    }

    public Student(String name, String educationLevel, String targetCareer, String targetYear) {
        this.name = name;
        this.educationLevel = educationLevel;
        this.targetCareer = targetCareer;
        this.targetYear = targetYear;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }

    public String getTargetCareer() {
        return targetCareer;
    }

    public void setTargetCareer(String targetCareer) {
        this.targetCareer = targetCareer;
    }

    public String getTargetYear() {
        return targetYear;
    }

    public void setTargetYear(String targetYear) {
        this.targetYear = targetYear;
    }

    @Override
    public String toString() {
        return "Student{" +
                "name='" + name + '\'' +
                ", educationLevel='" + educationLevel + '\'' +
                ", targetCareer='" + targetCareer + '\'' +
                ", targetYear='" + targetYear + '\'' +
                '}';
    }
}
