package com.careercompass.model;

import java.util.*;

/**
 * Represents a single formative multiple-choice question for weekly assessments,
 * aligned to a specific career track, skill, stage, month, and week.
 */
public class WeeklyAssessmentQuestion {

    private final String assessmentId;
    private final String careerTrack;
    private final String skill;
    private final String roadmapStage;
    private final int month;
    private final int week;
    private final String question;
    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;
    private final String correctOption; // 'A', 'B', 'C', or 'D'
    private final String explanation;

    public WeeklyAssessmentQuestion(String assessmentId, String careerTrack, String skill,
                                    String roadmapStage, int month, int week,
                                    String question, String optionA, String optionB,
                                    String optionC, String optionD, String correctOption,
                                    String explanation) {
        this.assessmentId = assessmentId;
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.roadmapStage = roadmapStage;
        this.month = month;
        this.week = week;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = (correctOption != null) ? correctOption.trim().toUpperCase() : "A";
        this.explanation = explanation;
    }

    public String getAssessmentId() {
        return assessmentId;
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public String getRoadmapStage() {
        return roadmapStage;
    }

    public int getMonth() {
        return month;
    }

    public int getWeek() {
        return week;
    }

    public String getQuestion() {
        return question;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public String getExplanation() {
        return explanation;
    }

    /**
     * Returns the text of the correct answer.
     */
    public String getCorrectAnswerText() {
        switch (correctOption) {
            case "B": return optionB;
            case "C": return optionC;
            case "D": return optionD;
            case "A":
            default:  return optionA;
        }
    }

    public String getOptionText(String opt) {
        if (opt == null) return "";
        switch (opt.trim().toUpperCase()) {
            case "B": return optionB;
            case "C": return optionC;
            case "D": return optionD;
            case "A":
            default:  return optionA;
        }
    }

    /**
     * Creates a new instance of this question with answer option order randomized
     * while mathematically preserving the correctness of the answer.
     */
    public WeeklyAssessmentQuestion withRandomizedOptions() {
        String correctText = getCorrectAnswerText();

        List<String> options = new ArrayList<>(List.of(optionA, optionB, optionC, optionD));
        Collections.shuffle(options);

        String newOptA = options.get(0);
        String newOptB = options.get(1);
        String newOptC = options.get(2);
        String newOptD = options.get(3);

        String newCorrectOpt = "A";
        if (newOptB.equals(correctText)) {
            newCorrectOpt = "B";
        } else if (newOptC.equals(correctText)) {
            newCorrectOpt = "C";
        } else if (newOptD.equals(correctText)) {
            newCorrectOpt = "D";
        }

        return new WeeklyAssessmentQuestion(
                this.assessmentId,
                this.careerTrack,
                this.skill,
                this.roadmapStage,
                this.month,
                this.week,
                this.question,
                newOptA,
                newOptB,
                newOptC,
                newOptD,
                newCorrectOpt,
                this.explanation
        );
    }
}
