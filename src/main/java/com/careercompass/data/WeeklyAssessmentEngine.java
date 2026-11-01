package com.careercompass.data;

import com.careercompass.model.AppState;
import com.careercompass.model.WeeklyAssessment;
import com.careercompass.model.WeeklyAssessmentQuestion;
import com.careercompass.model.WeeklyAssessmentResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Engine responsible for generating, grading, and recording weekly formative learning assessments.
 * Immediately grades 5-question assessments.
 * Passing benchmark: 80% or higher = Pass; below 80% = Needs Review.
 */
public class WeeklyAssessmentEngine {

    private final WeeklyAssessmentRepository questionRepository;

    public WeeklyAssessmentEngine() {
        this(WeeklyAssessmentRepository.getInstance());
    }

    public WeeklyAssessmentEngine(WeeklyAssessmentRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /**
     * Creates a new 5-question assessment with randomized question order
     * and randomized answer options preserving correctness.
     */
    public WeeklyAssessment startAssessment(String careerTrack, String skill, int weekNumber) {
        return questionRepository.generateAssessment(careerTrack, skill, weekNumber);
    }

    /**
     * Grades an assessment session immediately against user submitted answers.
     * Evaluates whether the student achieves the >= 80% passing threshold (at least 4 of 5 correct).
     * Automatically updates WeeklyProgressTracker according to pass rules.
     */
    public WeeklyAssessmentResult gradeAssessment(WeeklyAssessment assessment, Map<String, String> userAnswers) {
        if (assessment == null) {
            throw new IllegalArgumentException("WeeklyAssessment cannot be null");
        }

        List<WeeklyAssessmentResult.QuestionReview> reviews = new ArrayList<>();
        int correctCount = 0;

        for (WeeklyAssessmentQuestion q : assessment.getQuestions()) {
            String selected = (userAnswers != null) ? userAnswers.get(q.getAssessmentId()) : null;
            boolean isCorrect = (selected != null && selected.trim().equalsIgnoreCase(q.getCorrectOption()));
            if (isCorrect) {
                correctCount++;
            }
            reviews.add(new WeeklyAssessmentResult.QuestionReview(q, selected, isCorrect));
        }

        WeeklyAssessmentResult result = new WeeklyAssessmentResult(
                assessment.getCareerTrack(),
                assessment.getSkill(),
                assessment.getWeekNumber(),
                correctCount,
                assessment.getQuestionCount(),
                reviews
        );

        // Record in progress tracker
        AppState.getInstance().getWeeklyProgressTracker().recordResult(result);

        return result;
    }
}
