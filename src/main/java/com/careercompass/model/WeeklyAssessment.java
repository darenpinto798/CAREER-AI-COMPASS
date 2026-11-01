package com.careercompass.model;

import java.util.Collections;
import java.util.List;

/**
 * Container representing an active 5-question weekly formative assessment.
 */
public class WeeklyAssessment {

    private final String careerTrack;
    private final String skill;
    private final int weekNumber;
    private final List<WeeklyAssessmentQuestion> questions;

    public WeeklyAssessment(String careerTrack, String skill, int weekNumber, List<WeeklyAssessmentQuestion> questions) {
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.weekNumber = weekNumber;
        this.questions = (questions != null) ? Collections.unmodifiableList(questions) : Collections.emptyList();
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

    public List<WeeklyAssessmentQuestion> getQuestions() {
        return questions;
    }

    public int getQuestionCount() {
        return questions.size();
    }
}
