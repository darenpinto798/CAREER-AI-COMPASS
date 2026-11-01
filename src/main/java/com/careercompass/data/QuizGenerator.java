package com.careercompass.data;

import com.careercompass.model.Question;
import com.careercompass.model.QuizQuestion;

import java.security.SecureRandom;
import java.util.*;

/**
 * Generates balanced, objective 20-question quizzes for a chosen career track
 * based on blueprint quotas and randomizes both question selection and answer options.
 */
public class QuizGenerator {
    private final QuestionBankRepository questionBankRepo;
    private final QuizBlueprintRepository blueprintRepo;
    private final SecureRandom random;

    public QuizGenerator() {
        this(QuestionBankRepository.getInstance(), QuizBlueprintRepository.getInstance(), new SecureRandom());
    }

    public QuizGenerator(QuestionBankRepository questionBankRepo, QuizBlueprintRepository blueprintRepo, SecureRandom random) {
        this.questionBankRepo = questionBankRepo;
        this.blueprintRepo = blueprintRepo;
        this.random = random;
    }

    /**
     * Generates a 20-question quiz for the specified career track following the blueprint quotas.
     */
    public List<QuizQuestion> generateQuiz(String careerTrack) {
        if (careerTrack == null || careerTrack.trim().isEmpty()) {
            throw new IllegalArgumentException("Career track cannot be null or empty");
        }

        Map<String, Integer> blueprint = blueprintRepo.getBlueprintForCareer(careerTrack);
        List<Question> selectedQuestions = new ArrayList<>(20);
        Set<String> selectedIds = new HashSet<>();

        // 1-5: For each skill in the blueprint, shuffle pool and select required quota
        for (Map.Entry<String, Integer> entry : blueprint.entrySet()) {
            String skill = entry.getKey();
            int quota = entry.getValue();

            List<Question> pool = new ArrayList<>(questionBankRepo.getQuestionsForSkill(careerTrack, skill));
            if (pool.size() < quota) {
                throw new IllegalStateException(String.format(
                        "Insufficient questions in pool for career '%s', skill '%s'. Blueprint requires %d, but only %d available.",
                        careerTrack, skill, quota, pool.size()));
            }

            // Shuffle skill pool with SecureRandom
            Collections.shuffle(pool, random);

            // Select required quota
            for (int i = 0; i < quota; i++) {
                Question q = pool.get(i);
                if (selectedIds.contains(q.getQuestionId())) {
                    throw new IllegalStateException("Duplicate question selected: " + q.getQuestionId());
                }
                selectedIds.add(q.getQuestionId());
                selectedQuestions.add(q);
            }
        }

        if (selectedQuestions.size() != 20) {
            throw new IllegalStateException(String.format(
                    "Generated quiz has %d questions, expected exactly 20 for '%s'",
                    selectedQuestions.size(), careerTrack));
        }

        // 7. Shuffle the final 20 questions
        Collections.shuffle(selectedQuestions, random);

        // Wrap into QuizQuestion instances, randomizing answer options for each
        List<QuizQuestion> quizQuestions = new ArrayList<>(20);
        for (Question q : selectedQuestions) {
            quizQuestions.add(new QuizQuestion(q, random));
        }

        return quizQuestions;
    }
}
