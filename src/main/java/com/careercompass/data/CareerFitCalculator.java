package com.careercompass.data;

import com.careercompass.model.CareerFit;
import com.careercompass.model.SkillProfile;

import java.util.*;

/**
 * Calculates demonstrated career fit across all 8 career tracks using demonstrated
 * quiz skill performance and weight configuration from career_skill_weights.csv.
 */
public class CareerFitCalculator {
    private final CareerWeightsRepository weightsRepo;

    public CareerFitCalculator() {
        this(CareerWeightsRepository.getInstance());
    }

    public CareerFitCalculator(CareerWeightsRepository weightsRepo) {
        this.weightsRepo = weightsRepo;
    }

    /**
     * Calculates career fit rankings for all 8 tracks based on the demonstrated SkillProfile.
     * Missing skills that were not assessed in the selected quiz are handled explicitly:
     * they are treated as 0% demonstrated score (unverified), ensuring no inflated assumptions.
     */
    public List<CareerFit> calculateRankings(SkillProfile skillProfile, String selectedCareerTrack) {
        if (skillProfile == null) {
            throw new IllegalArgumentException("SkillProfile cannot be null");
        }

        List<CareerFit> rankings = new ArrayList<>();
        List<String> allCareers = weightsRepo.getAllCareerTracks();

        for (String career : allCareers) {
            Map<String, Double> weights = weightsRepo.getWeightsForCareer(career);
            double totalWeightedScore = 0.0;
            int assessedCount = 0;
            Map<String, Double> contributions = new LinkedHashMap<>();

            for (Map.Entry<String, Double> entry : weights.entrySet()) {
                String skillName = entry.getKey();
                double weight = entry.getValue();

                double score;
                if (skillProfile.hasSkill(skillName)) {
                    score = skillProfile.getSkillScore(skillName);
                    assessedCount++;
                } else {
                    // Explicit handling: Unassessed skills have 0.0% demonstrated score
                    score = 0.0;
                }

                double contribution = (score * weight); // scale 0 to 100 * weight
                totalWeightedScore += contribution;
                contributions.put(skillName, contribution);
            }

            boolean isTarget = career.equalsIgnoreCase(selectedCareerTrack);
            CareerFit cf = new CareerFit(career, totalWeightedScore, assessedCount, weights.size(), isTarget, contributions);
            rankings.add(cf);
        }

        // Sort descending by fitScore
        Collections.sort(rankings);
        return rankings;
    }
}
