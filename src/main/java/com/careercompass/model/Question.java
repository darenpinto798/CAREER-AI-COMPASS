package com.careercompass.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing an objective question parsed from question_bank.csv.
 */
public class Question {
    private final String questionId;
    private final String careerTrack;
    private final String skill;
    private final String difficulty;
    private final String questionText;
    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;
    private final String correctOption;
    private final String explanation;

    public Question(String questionId, String careerTrack, String skill, String difficulty,
                    String questionText, String optionA, String optionB, String optionC,
                    String optionD, String correctOption, String explanation) {
        this.questionId = questionId;
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.difficulty = difficulty;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption != null ? correctOption.trim().toUpperCase() : "A";
        this.explanation = explanation;
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getQuestionText() {
        return questionText;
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
     * Converts options A, B, C, D into AnswerOption objects with verified correctness.
     */
    public List<AnswerOption> getRawOptions() {
        List<AnswerOption> options = new ArrayList<>(4);
        options.add(new AnswerOption(optionA, "A".equalsIgnoreCase(correctOption)));
        options.add(new AnswerOption(optionB, "B".equalsIgnoreCase(correctOption)));
        options.add(new AnswerOption(optionC, "C".equalsIgnoreCase(correctOption)));
        options.add(new AnswerOption(optionD, "D".equalsIgnoreCase(correctOption)));
        return options;
    }

    @Override
    public String toString() {
        return "Question{" +
                "id='" + questionId + '\'' +
                ", career='" + careerTrack + '\'' +
                ", skill='" + skill + '\'' +
                ", difficulty='" + difficulty + '\'' +
                '}';
    }
}
