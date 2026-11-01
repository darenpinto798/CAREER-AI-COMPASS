package com.careercompass.model;

/**
 * Model representing an individual answer option for an objective quiz question.
 * Holds the option text and its true correctness state, allowing safe randomization.
 */
public class AnswerOption {
    private final String text;
    private final boolean isCorrect;

    public AnswerOption(String text, boolean isCorrect) {
        this.text = text != null ? text.trim() : "";
        this.isCorrect = isCorrect;
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    @Override
    public String toString() {
        return "AnswerOption{" +
                "text='" + text + '\'' +
                ", isCorrect=" + isCorrect +
                '}';
    }
}
