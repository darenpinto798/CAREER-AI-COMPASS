package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model representing an actionable learning milestone generated from roadmap_blueprint.csv,
 * combined with the student's demonstrated assessment performance.
 */
public class RoadmapMilestone {

    public enum MilestoneStatus {
        MASTERED,            // Demonstrated score >= target_score
        READY_TO_LEARN,      // Has gap, all prerequisite competencies are satisfied
        LOCKED_PREREQUISITE  // Has gap, but 1 or more prerequisite competencies are not yet satisfied
    }

    private final String careerTrack;
    private final String skill;
    private final String stage;                // "Foundation", "Intermediate", "Advanced"
    private final List<String> prerequisites;  // Semicolon-separated in CSV
    private final double targetScore;
    private final String basePriority;         // "High", "Medium", "Low"
    private final int estimatedWeeks;
    private final List<String> recommendedTopics;
    private final String milestoneGoal;

    // Evaluated dynamic state
    private double demonstratedScore;
    private boolean hasGap;
    private double scoreGap;
    private boolean prerequisitesMet;
    private List<String> unmetPrerequisites = new ArrayList<>();
    private MilestoneStatus status;

    public RoadmapMilestone(String careerTrack, String skill, String stage,
                            List<String> prerequisites, double targetScore,
                            String basePriority, int estimatedWeeks,
                            List<String> recommendedTopics, String milestoneGoal) {
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.stage = stage;
        this.prerequisites = prerequisites != null ? Collections.unmodifiableList(prerequisites) : Collections.emptyList();
        this.targetScore = targetScore;
        this.basePriority = basePriority;
        this.estimatedWeeks = estimatedWeeks;
        this.recommendedTopics = recommendedTopics != null ? Collections.unmodifiableList(recommendedTopics) : Collections.emptyList();
        this.milestoneGoal = milestoneGoal;
    }

    /**
     * Evaluates this milestone against student's demonstrated score and prerequisite statuses.
     */
    public void evaluate(double demonstratedScore, boolean prerequisitesMet, List<String> unmetPrerequisites) {
        this.demonstratedScore = demonstratedScore;
        this.hasGap = demonstratedScore < targetScore;
        this.scoreGap = Math.max(0.0, targetScore - demonstratedScore);
        this.prerequisitesMet = prerequisitesMet;
        this.unmetPrerequisites = unmetPrerequisites != null ? new ArrayList<>(unmetPrerequisites) : new ArrayList<>();

        if (!this.hasGap) {
            this.status = MilestoneStatus.MASTERED;
        } else if (this.prerequisitesMet) {
            this.status = MilestoneStatus.READY_TO_LEARN;
        } else {
            this.status = MilestoneStatus.LOCKED_PREREQUISITE;
        }
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public String getStage() {
        return stage;
    }

    public List<String> getPrerequisites() {
        return prerequisites;
    }

    public double getTargetScore() {
        return targetScore;
    }

    public String getBasePriority() {
        return basePriority;
    }

    public int getEstimatedWeeks() {
        return estimatedWeeks;
    }

    public List<String> getRecommendedTopics() {
        return recommendedTopics;
    }

    public String getMilestoneGoal() {
        return milestoneGoal;
    }

    public double getDemonstratedScore() {
        return demonstratedScore;
    }

    public boolean hasGap() {
        return hasGap;
    }

    public double getScoreGap() {
        return scoreGap;
    }

    public boolean isPrerequisitesMet() {
        return prerequisitesMet;
    }

    public List<String> getUnmetPrerequisites() {
        return Collections.unmodifiableList(unmetPrerequisites);
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public int getStageNumeric() {
        if ("Foundation".equalsIgnoreCase(stage)) return 1;
        if ("Intermediate".equalsIgnoreCase(stage)) return 2;
        if ("Advanced".equalsIgnoreCase(stage)) return 3;
        return 4;
    }

    public int getPriorityNumeric() {
        if ("High".equalsIgnoreCase(basePriority)) return 1;
        if ("Medium".equalsIgnoreCase(basePriority)) return 2;
        return 3;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) — Score: %.0f / Target: %.0f — %s",
                stage, skill, basePriority, demonstratedScore, targetScore, status);
    }
}
