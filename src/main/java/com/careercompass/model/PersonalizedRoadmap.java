package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated personalized learning roadmap for a specific career track,
 * separating immediate active learning goals, locked dependencies, and mastered milestones.
 */
public class PersonalizedRoadmap {
    private final String careerTrack;
    private final List<RoadmapMilestone> allMilestones;
    private final List<RoadmapMilestone> readyMilestones;
    private final List<RoadmapMilestone> lockedMilestones;
    private final List<RoadmapMilestone> masteredMilestones;
    private final List<RoadmapMilestone> activeLearningPath;
    private final int totalEstimatedWeeks;

    public PersonalizedRoadmap(String careerTrack,
                               List<RoadmapMilestone> allMilestones,
                               List<RoadmapMilestone> readyMilestones,
                               List<RoadmapMilestone> lockedMilestones,
                               List<RoadmapMilestone> masteredMilestones) {
        this.careerTrack = careerTrack;
        this.allMilestones = Collections.unmodifiableList(allMilestones);
        this.readyMilestones = Collections.unmodifiableList(readyMilestones);
        this.lockedMilestones = Collections.unmodifiableList(lockedMilestones);
        this.masteredMilestones = Collections.unmodifiableList(masteredMilestones);

        // Combined active learning path: Ready milestones first, then locked
        List<RoadmapMilestone> combined = new ArrayList<>();
        combined.addAll(readyMilestones);
        combined.addAll(lockedMilestones);
        this.activeLearningPath = Collections.unmodifiableList(combined);

        // Calculate total weeks for unmet learning gaps
        this.totalEstimatedWeeks = activeLearningPath.stream()
                .mapToInt(RoadmapMilestone::getEstimatedWeeks)
                .sum();
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public List<RoadmapMilestone> getAllMilestones() {
        return allMilestones;
    }

    public List<RoadmapMilestone> getReadyMilestones() {
        return readyMilestones;
    }

    public List<RoadmapMilestone> getLockedMilestones() {
        return lockedMilestones;
    }

    public List<RoadmapMilestone> getMasteredMilestones() {
        return masteredMilestones;
    }

    public List<RoadmapMilestone> getActiveLearningPath() {
        return activeLearningPath;
    }

    public int getTotalEstimatedWeeks() {
        return totalEstimatedWeeks;
    }

    public int getMasteredCount() {
        return masteredMilestones.size();
    }

    public int getGapCount() {
        return activeLearningPath.size();
    }

    public boolean hasSkillGap(String skill) {
        return activeLearningPath.stream().anyMatch(m -> m.getSkill().equalsIgnoreCase(skill));
    }

    public RoadmapMilestone getMilestone(String skill) {
        for (RoadmapMilestone m : allMilestones) {
            if (m.getSkill().equalsIgnoreCase(skill)) {
                return m;
            }
        }
        return null;
    }
}
