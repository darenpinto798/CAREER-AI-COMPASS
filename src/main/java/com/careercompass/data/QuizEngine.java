package com.careercompass.data;

import com.careercompass.model.*;

import java.util.*;

/**
 * QuizEngine manages active quiz state, answer tracking, validation,
 * score calculation, SkillProfile construction, and career fit evaluation.
 */
public class QuizEngine {
    private final String candidateName;
    private final String careerTrack;
    private final List<QuizQuestion> questions;
    private final Map<String, Integer> userAnswers = new LinkedHashMap<>();
    private final CareerFitCalculator fitCalculator;

    public QuizEngine(String candidateName, String careerTrack, List<QuizQuestion> questions) {
        this(candidateName, careerTrack, questions, new CareerFitCalculator());
    }

    public QuizEngine(String candidateName, String careerTrack, List<QuizQuestion> questions, CareerFitCalculator fitCalculator) {
        this.candidateName = candidateName != null ? candidateName : "Student";
        this.careerTrack = careerTrack;
        this.questions = questions;
        this.fitCalculator = fitCalculator;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public int getQuestionCount() {
        return questions.size();
    }

    public QuizQuestion getQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            throw new IndexOutOfBoundsException("Invalid question index: " + index);
        }
        return questions.get(index);
    }

    /**
     * Records an answer for the given question index.
     * Preserves answer in both the QuizQuestion object and userAnswers map.
     */
    public void recordAnswer(int questionIndex, int selectedOptionIndex) {
        QuizQuestion q = getQuestion(questionIndex);
        q.setUserSelectedOptionIndex(selectedOptionIndex);
        userAnswers.put(q.getQuestion().getQuestionId(), selectedOptionIndex);
    }

    /**
     * Retrieves previously recorded answer for question index, or null if unanswered.
     */
    public Integer getRecordedAnswer(int questionIndex) {
        QuizQuestion q = getQuestion(questionIndex);
        return q.getUserSelectedOptionIndex();
    }

    public boolean isQuestionAnswered(int questionIndex) {
        return getQuestion(questionIndex).isAnswered();
    }

    public boolean areAllQuestionsAnswered() {
        return getUnansweredQuestionIndices().isEmpty();
    }

    public List<Integer> getUnansweredQuestionIndices() {
        List<Integer> unanswered = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            if (!questions.get(i).isAnswered()) {
                unanswered.add(i);
            }
        }
        return unanswered;
    }

    /**
     * Evaluates quiz performance, computes skill-wise breakdown and cross-career fit.
     */
    public QuizResult evaluateQuiz() {
        if (!areAllQuestionsAnswered()) {
            throw new IllegalStateException("Cannot evaluate quiz: " + getUnansweredQuestionIndices().size() + " questions are unanswered.");
        }

        int totalCorrect = 0;
        Map<String, int[]> skillCounts = new LinkedHashMap<>(); // skill -> [correct, total]

        for (QuizQuestion qq : questions) {
            String skill = qq.getQuestion().getSkill();
            skillCounts.putIfAbsent(skill, new int[]{0, 0});
            skillCounts.get(skill)[1]++; // total count

            if (qq.isUserCorrect()) {
                totalCorrect++;
                skillCounts.get(skill)[0]++; // correct count
            }
        }

        List<SkillResult> skillResults = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : skillCounts.entrySet()) {
            String skill = entry.getKey();
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];
            skillResults.add(new SkillResult(skill, correct, total));
        }

        SkillProfile skillProfile = new SkillProfile(careerTrack, skillResults);
        List<CareerFit> careerRankings = fitCalculator.calculateRankings(skillProfile, careerTrack);

        return new QuizResult(candidateName, careerTrack, totalCorrect, questions.size(),
                skillProfile, careerRankings, questions);
    }
}
