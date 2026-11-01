package com.careercompass.model;

/**
 * Model class representing a technical or soft skill with current and required proficiency levels.
 */
public class Skill {
    private String name;
    private String category;
    private int currentLevel;   // 1 to 5 scale
    private int requiredLevel;  // 1 to 5 scale
    private String description;

    public Skill(String name, String category, int currentLevel, int requiredLevel, String description) {
        this.name = name;
        this.category = category;
        this.currentLevel = currentLevel;
        this.requiredLevel = requiredLevel;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(int requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isBelowRequired() {
        return currentLevel < requiredLevel;
    }

    public int getGap() {
        return currentLevel - requiredLevel;
    }

    public String getGapStatus() {
        int diff = currentLevel - requiredLevel;
        if (diff < 0) {
            return "Gap (" + diff + " lvl)";
        } else if (diff == 0) {
            return "Met Target";
        } else {
            return "Exceeds (+" + diff + ")";
        }
    }

    public static String getLevelLabel(int level) {
        return switch (level) {
            case 1 -> "1 - Novice";
            case 2 -> "2 - Beginner";
            case 3 -> "3 - Intermediate";
            case 4 -> "4 - Advanced";
            case 5 -> "5 - Expert";
            default -> level + " - Custom";
        };
    }
}
