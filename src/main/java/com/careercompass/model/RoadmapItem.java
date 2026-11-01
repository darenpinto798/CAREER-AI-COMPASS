package com.careercompass.model;

/**
 * Model class representing a personalized learning or milestone recommendation item.
 */
public class RoadmapItem {
    private String title;
    private String type; // Course, Certification, Project Idea
    private String description;
    private String estimatedTime;
    private boolean completed;

    public RoadmapItem(String title, String type, String description, String estimatedTime, boolean completed) {
        this.title = title;
        this.type = type;
        this.description = description;
        this.estimatedTime = estimatedTime;
        this.completed = completed;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(String estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
