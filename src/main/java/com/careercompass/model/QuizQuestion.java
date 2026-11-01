package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Encapsulates an active quiz question with randomized answer options and user's selected choice.
 */
public class QuizQuestion {
    private final Question question;
    private final List<AnswerOption> shuffledOptions;
    private final int correctOptionIndex;
    private Integer userSelectedOptionIndex; // null if unanswered

    public QuizQuestion(Question question, Random random) {
        this.question = question;
        List<AnswerOption> options = new ArrayList<>(question.getRawOptions());
        // Randomize the 4 answer choices using the secure random source
        Collections.shuffle(options, random);
        this.shuffledOptions = Collections.unmodifiableList(options);

        // Determine the new correct index after randomization
        int foundCorrect = -1;
        for (int i = 0; i < shuffledOptions.size(); i++) {
            if (shuffledOptions.get(i).isCorrect()) {
                foundCorrect = i;
                break;
            }
        }
        if (foundCorrect == -1) {
            throw new IllegalStateException("Question " + question.getQuestionId() + " has no correct answer marked!");
        }
        this.correctOptionIndex = foundCorrect;
        this.userSelectedOptionIndex = null;
    }

    public Question getQuestion() {
        return question;
    }

    public List<AnswerOption> getShuffledOptions() {
        return shuffledOptions;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public Integer getUserSelectedOptionIndex() {
        return userSelectedOptionIndex;
    }

    public void setUserSelectedOptionIndex(Integer userSelectedOptionIndex) {
        this.userSelectedOptionIndex = userSelectedOptionIndex;
    }

    public boolean isAnswered() {
        return userSelectedOptionIndex != null && userSelectedOptionIndex >= 0 && userSelectedOptionIndex < shuffledOptions.size();
    }

    public boolean isUserCorrect() {
        return isAnswered() && userSelectedOptionIndex == correctOptionIndex;
    }

    public AnswerOption getUserSelectedOption() {
        if (!isAnswered()) return null;
        return shuffledOptions.get(userSelectedOptionIndex);
    }

    public AnswerOption getCorrectOption() {
        return shuffledOptions.get(correctOptionIndex);
    }
}
