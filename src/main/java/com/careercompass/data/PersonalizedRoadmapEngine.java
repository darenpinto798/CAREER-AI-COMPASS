package com.careercompass.data;

import com.careercompass.model.PersonalizedRoadmap;
import com.careercompass.model.RoadmapMilestone;
import com.careercompass.model.SkillProfile;

import java.util.*;

/**
 * PersonalizedRoadmapEngine evaluates a student's demonstrated skill profile against
 * roadmap_blueprint.csv to generate an adaptive, prioritized learning roadmap.
 */
public class PersonalizedRoadmapEngine {
    private final RoadmapBlueprintRepository blueprintRepo;

    public PersonalizedRoadmapEngine() {
        this(RoadmapBlueprintRepository.getInstance());
    }

    public PersonalizedRoadmapEngine(RoadmapBlueprintRepository blueprintRepo) {
        this.blueprintRepo = blueprintRepo;
    }

    /**
     * Generates a personalized roadmap for a candidate's demonstrated skill profile and target career.
     */
    public PersonalizedRoadmap generateRoadmap(SkillProfile skillProfile, String careerTrack) {
        Map<String, Double> scores = skillProfile != null ? skillProfile.getSkillScores() : Collections.emptyMap();
        return generateRoadmap(scores, careerTrack);
    }

    /**
     * Generates a personalized roadmap from a direct map of skill scores and target career.
     */
    public PersonalizedRoadmap generateRoadmap(Map<String, Double> skillScores, String careerTrack) {
        if (careerTrack == null || careerTrack.trim().isEmpty()) {
            throw new IllegalArgumentException("Career track cannot be null or empty");
        }

        List<RoadmapMilestone> rawBlueprint = blueprintRepo.getBlueprintForCareer(careerTrack);

        // Pre-index target scores for prerequisites lookup within the career track
        Map<String, Double> targetScoresBySkill = new HashMap<>();
        for (RoadmapMilestone m : rawBlueprint) {
            targetScoresBySkill.put(m.getSkill().toLowerCase(), m.getTargetScore());
        }

        List<RoadmapMilestone> allEvaluated = new ArrayList<>();
        List<RoadmapMilestone> readyMilestones = new ArrayList<>();
        List<RoadmapMilestone> lockedMilestones = new ArrayList<>();
        List<RoadmapMilestone> masteredMilestones = new ArrayList<>();

        for (RoadmapMilestone raw : rawBlueprint) {
            // Clone or create fresh milestone for this evaluation
            RoadmapMilestone milestone = new RoadmapMilestone(
                    raw.getCareerTrack(), raw.getSkill(), raw.getStage(),
                    raw.getPrerequisites(), raw.getTargetScore(), raw.getBasePriority(),
                    raw.getEstimatedWeeks(), raw.getRecommendedTopics(), raw.getMilestoneGoal()
            );

            // Fetch demonstrated score (0.0 if unassessed)
            double demonstrated = getScoreForSkill(skillScores, milestone.getSkill());

            // Check prerequisites
            List<String> unmetPrereqs = new ArrayList<>();
            for (String prereq : milestone.getPrerequisites()) {
                double prereqScore = getScoreForSkill(skillScores, prereq);
                double prereqTarget = targetScoresBySkill.getOrDefault(prereq.toLowerCase(), 70.0);
                if (prereqScore < prereqTarget) {
                    unmetPrereqs.add(prereq);
                }
            }
            boolean prereqsMet = unmetPrereqs.isEmpty();

            milestone.evaluate(demonstrated, prereqsMet, unmetPrereqs);
            allEvaluated.add(milestone);

            if (milestone.getStatus() == RoadmapMilestone.MilestoneStatus.MASTERED) {
                masteredMilestones.add(milestone);
            } else if (milestone.getStatus() == RoadmapMilestone.MilestoneStatus.READY_TO_LEARN) {
                readyMilestones.add(milestone);
            } else {
                lockedMilestones.add(milestone);
            }
        }

        // Sorting comparator for prioritized sequencing:
        // 1. Stage (Foundation first, then Intermediate, then Advanced)
        // 2. Base Priority (High first, then Medium, then Low)
        // 3. Gap size (largest score deficit first)
        Comparator<RoadmapMilestone> priorityComparator = Comparator
                .comparingInt(RoadmapMilestone::getStageNumeric)
                .thenComparingInt(RoadmapMilestone::getPriorityNumeric)
                .thenComparing((m1, m2) -> Double.compare(m2.getScoreGap(), m1.getScoreGap()));

        readyMilestones.sort(priorityComparator);
        lockedMilestones.sort(priorityComparator);
        masteredMilestones.sort(priorityComparator);

        return new PersonalizedRoadmap(careerTrack, allEvaluated, readyMilestones, lockedMilestones, masteredMilestones);
    }

    private double getScoreForSkill(Map<String, Double> skillScores, String skillName) {
        if (skillScores == null || skillName == null) return 0.0;
        for (Map.Entry<String, Double> entry : skillScores.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(skillName.trim())) {
                return entry.getValue();
            }
        }
        return 0.0;
    }
}
