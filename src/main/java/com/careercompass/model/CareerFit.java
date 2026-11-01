package com.careercompass.model;

import java.util.Map;

/**
 * Model representing career fit evaluation and cross-career comparison ranking.
 */
public class CareerFit implements Comparable<CareerFit> {
    private final String careerTrack;
    private final double fitScore;           // 0.0 to 100.0 (demonstrated fit based on weights)
    private final int assessedSkillCount;
    private final int totalRequiredSkillCount;
    private final double coveragePercentage; // percentage of required skills that were evaluated
    private final boolean isTargetCareer;
    private final String alignmentTier;
    private final Map<String, Double> skillContributions; // skill -> (score * weight) contribution

    public CareerFit(String careerTrack, double fitScore, int assessedSkillCount,
                     int totalRequiredSkillCount, boolean isTargetCareer,
                     Map<String, Double> skillContributions) {
        this.careerTrack = careerTrack;
        this.fitScore = Math.min(100.0, Math.max(0.0, fitScore));
        this.assessedSkillCount = assessedSkillCount;
        this.totalRequiredSkillCount = totalRequiredSkillCount;
        this.coveragePercentage = totalRequiredSkillCount > 0
                ? ((double) assessedSkillCount / totalRequiredSkillCount) * 100.0 : 0.0;
        this.isTargetCareer = isTargetCareer;
        this.skillContributions = skillContributions;

        if (this.fitScore >= 75.0) {
            this.alignmentTier = "Top Match";
        } else if (this.fitScore >= 60.0) {
            this.alignmentTier = "Strong Fit";
        } else if (this.fitScore >= 45.0) {
            this.alignmentTier = "Moderate Fit";
        } else if (this.fitScore >= 30.0) {
            this.alignmentTier = "Developing Fit";
        } else {
            this.alignmentTier = "Needs Foundation";
        }
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public double getFitScore() {
        return fitScore;
    }

    public int getAssessedSkillCount() {
        return assessedSkillCount;
    }

    public int getTotalRequiredSkillCount() {
        return totalRequiredSkillCount;
    }

    public double getCoveragePercentage() {
        return coveragePercentage;
    }

    public boolean isTargetCareer() {
        return isTargetCareer;
    }

    public String getAlignmentTier() {
        return alignmentTier;
    }

    public Map<String, Double> getSkillContributions() {
        return skillContributions;
    }

    public String getFormattedFitScore() {
        return String.format("%.0f%%", fitScore);
    }

    public String getCoverageDescription() {
        return String.format("%d of %d skills assessed (%.0f%% coverage)",
                assessedSkillCount, totalRequiredSkillCount, coveragePercentage);
    }

    @Override
    public int compareTo(CareerFit o) {
        // Sort descending by fitScore
        return Double.compare(o.fitScore, this.fitScore);
    }

    @Override
    public String toString() {
        return careerTrack + " — " + getFormattedFitScore() + " (" + alignmentTier + ")";
    }
}
