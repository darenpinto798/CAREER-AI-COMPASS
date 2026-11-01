package com.careercompass.model;

import java.util.Collections;
import java.util.List;

/**
 * Aggregated result of a completed objective assessment quiz attempt.
 */
public class QuizResult {
    private final String candidateName;
    private final String selectedCareerTrack;
    private final int totalQuestions;
    private final int correctAnswers;
    private final double overallScore;
    private final SkillProfile skillProfile;
    private final List<CareerFit> careerRankings;
    private final List<QuizQuestion> questions;

    public QuizResult(String candidateName, String selectedCareerTrack,
                      int correctAnswers, int totalQuestions,
                      SkillProfile skillProfile,
                      List<CareerFit> careerRankings,
                      List<QuizQuestion> questions) {
        this.candidateName = candidateName;
        this.selectedCareerTrack = selectedCareerTrack;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
        this.overallScore = totalQuestions > 0 ? ((double) correctAnswers / totalQuestions) * 100.0 : 0.0;
        this.skillProfile = skillProfile;
        this.careerRankings = Collections.unmodifiableList(careerRankings);
        this.questions = Collections.unmodifiableList(questions);
    }

    public String getCandidateName() {
        return candidateName;
    }

    public String getSelectedCareerTrack() {
        return selectedCareerTrack;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public SkillProfile getSkillProfile() {
        return skillProfile;
    }

    public List<CareerFit> getCareerRankings() {
        return careerRankings;
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public String getPerformanceTier() {
        if (overallScore >= 80.0) return "Strong Demonstrated Competency";
        if (overallScore >= 60.0) return "Developing Competency";
        return "Needs Foundational Improvement";
    }

    public CareerFit getTargetCareerFit() {
        for (CareerFit cf : careerRankings) {
            if (cf.getCareerTrack().equalsIgnoreCase(selectedCareerTrack)) {
                return cf;
            }
        }
        return null;
    }
}
