package com.careercompass.model;

/**
 * Model representing demonstrated proficiency in a specific skill based on quiz performance.
 */
public class SkillResult {
    private final String skill;
    private final int correctCount;
    private final int totalCount;
    private final double scorePercentage;
    private final String classification; // "Strong", "Developing", "Needs Improvement"

    public SkillResult(String skill, int correctCount, int totalCount) {
        this.skill = skill;
        this.correctCount = correctCount;
        this.totalCount = totalCount;
        this.scorePercentage = totalCount > 0 ? ((double) correctCount / totalCount) * 100.0 : 0.0;

        if (this.scorePercentage >= 80.0) {
            this.classification = "Strong";
        } else if (this.scorePercentage >= 60.0) {
            this.classification = "Developing";
        } else {
            this.classification = "Needs Improvement";
        }
    }

    public String getSkill() {
        return skill;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public double getScorePercentage() {
        return scorePercentage;
    }

    public String getClassification() {
        return classification;
    }

    public String getFormattedScore() {
        return String.format("%d / %d (%.0f%%)", correctCount, totalCount, scorePercentage);
    }

    @Override
    public String toString() {
        return skill + " — " + String.format("%.0f%%", scorePercentage) + " — " + classification;
    }
}
