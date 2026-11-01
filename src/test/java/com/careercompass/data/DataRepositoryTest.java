package com.careercompass.data;

import com.careercompass.model.Question;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class DataRepositoryTest {

    @Test
    @DisplayName("Verify QuestionBankRepository loads exactly 200 questions across 8 careers")
    void testQuestionBankVerification() {
        QuestionBankRepository repo = QuestionBankRepository.getInstance();

        assertEquals(200, repo.getQuestionCount(), "question_bank.csv must contain exactly 200 questions");
        assertEquals(200, repo.getAllQuestions().size());

        Set<String> careers = repo.getCareerTracks();
        assertEquals(8, careers.size(), "Must contain exactly 8 standardized career tracks");

        List<String> expectedCareers = List.of(
                "Cybersecurity",
                "AI / Machine Learning",
                "AI Security",
                "Quantum Computing",
                "Software Engineering",
                "Data Science",
                "Cloud / DevOps",
                "Web Development"
        );

        for (String career : expectedCareers) {
            assertTrue(careers.contains(career), "Missing career: " + career);
            List<Question> questions = repo.getQuestionsForCareer(career);
            assertEquals(25, questions.size(), "Each career must have a pool of 25 questions. Found: " + questions.size() + " for " + career);

            // Verify each question fields
            for (Question q : questions) {
                assertNotNull(q.getQuestionId());
                assertFalse(q.getQuestionId().isEmpty());
                assertEquals(career, q.getCareerTrack());
                assertNotNull(q.getSkill());
                assertNotNull(q.getQuestionText());
                assertNotNull(q.getOptionA());
                assertNotNull(q.getOptionB());
                assertNotNull(q.getOptionC());
                assertNotNull(q.getOptionD());
                assertTrue(List.of("A", "B", "C", "D").contains(q.getCorrectOption()));
                assertNotNull(q.getExplanation());
            }
        }
    }

    @Test
    @DisplayName("Verify QuizBlueprintRepository defines exactly 20-question quota per career")
    void testQuizBlueprintVerification() {
        QuizBlueprintRepository repo = QuizBlueprintRepository.getInstance();

        assertEquals(8, repo.getCareerTracks().size());

        for (String career : repo.getCareerTracks()) {
            Map<String, Integer> blueprint = repo.getBlueprintForCareer(career);
            assertNotNull(blueprint);
            int total = blueprint.values().stream().mapToInt(Integer::intValue).sum();
            assertEquals(20, total, "Blueprint for " + career + " must sum to exactly 20 questions");
        }
    }

    @Test
    @DisplayName("Verify CareerWeightsRepository defines weights summing to 1.0 for all 8 tracks")
    void testCareerWeightsVerification() {
        CareerWeightsRepository repo = CareerWeightsRepository.getInstance();

        List<String> careers = repo.getAllCareerTracks();
        assertEquals(8, careers.size());

        for (String career : careers) {
            Map<String, Double> weights = repo.getWeightsForCareer(career);
            assertNotNull(weights);
            assertFalse(weights.isEmpty());

            double sum = weights.values().stream().mapToDouble(Double::doubleValue).sum();
            assertEquals(1.0, sum, 0.02, "Weights for " + career + " must sum to 1.0");
        }
    }
}
