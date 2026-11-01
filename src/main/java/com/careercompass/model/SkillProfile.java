package com.careercompass.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrated skill profile derived solely from objective assessment quiz performance.
 * Input for downstream career fit and ranking calculations.
 */
public class SkillProfile {
    private final String assessedCareerTrack;
    private final List<SkillResult> skillResults;
    private final Map<String, Double> skillScores; // skill -> percentage (0.0 to 100.0)

    public SkillProfile(String assessedCareerTrack, List<SkillResult> skillResults) {
        this.assessedCareerTrack = assessedCareerTrack;
        this.skillResults = Collections.unmodifiableList(skillResults);
        this.skillScores = new LinkedHashMap<>();

        for (SkillResult sr : skillResults) {
            this.skillScores.put(sr.getSkill(), sr.getScorePercentage());
        }
    }

    public String getAssessedCareerTrack() {
        return assessedCareerTrack;
    }

    public List<SkillResult> getSkillResults() {
        return skillResults;
    }

    public Map<String, Double> getSkillScores() {
        return Collections.unmodifiableMap(skillScores);
    }

    /**
     * Returns true if this skill was assessed during the quiz.
     */
    public boolean hasSkill(String skillName) {
        return skillScores.containsKey(skillName);
    }

    /**
     * Returns demonstrated skill score (0-100%).
     * If the skill was unassessed, returns 0.0 (explicitly unverified).
     */
    public double getSkillScore(String skillName) {
        return skillScores.getOrDefault(skillName, 0.0);
    }
}
