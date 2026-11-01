package com.careercompass.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of a graded 5-question weekly learning assessment.
 * A score of 80% or higher is considered a Pass; below 80% requires Review.
 */
public class WeeklyAssessmentResult {

    public static class QuestionReview {
        private final WeeklyAssessmentQuestion question;
        private final String selectedOption;
        private final boolean correct;

        public QuestionReview(WeeklyAssessmentQuestion question, String selectedOption, boolean correct) {
            this.question = question;
            this.selectedOption = selectedOption;
            this.correct = correct;
        }

        public WeeklyAssessmentQuestion getQuestion() {
            return question;
        }

        public String getSelectedOption() {
            return selectedOption;
        }

        public boolean isCorrect() {
            return correct;
        }

        public String getSelectedText() {
            return question.getOptionText(selectedOption);
        }

        public String getCorrectText() {
            return question.getCorrectAnswerText();
        }

        public String getExplanation() {
            return question.getExplanation();
        }
    }

    private final String careerTrack;
    private final String skill;
    private final int weekNumber;
    private final int correctCount;
    private final int totalQuestions;
    private final double scorePercentage;
    private final boolean passed;
    private final LocalDateTime completedAt;
    private final List<QuestionReview> reviews;

    public WeeklyAssessmentResult(String careerTrack, String skill, int weekNumber,
                                  int correctCount, int totalQuestions,
                                  List<QuestionReview> reviews) {
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.weekNumber = weekNumber;
        this.correctCount = correctCount;
        this.totalQuestions = (totalQuestions > 0) ? totalQuestions : 5;
        this.scorePercentage = (correctCount * 100.0) / this.totalQuestions;
        this.passed = (this.scorePercentage >= 80.0);
        this.completedAt = LocalDateTime.now();
        this.reviews = (reviews != null) ? Collections.unmodifiableList(new ArrayList<>(reviews)) : Collections.emptyList();
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public int getWeekNumber() {
        return weekNumber;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getScorePercentage() {
        return scorePercentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public List<QuestionReview> getReviews() {
        return reviews;
    }

    public String getStatusDescription() {
        return passed ? "Pass" : "Needs Review";
    }
}
