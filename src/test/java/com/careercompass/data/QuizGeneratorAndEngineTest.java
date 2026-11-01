package com.careercompass.data;

import com.careercompass.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class QuizGeneratorAndEngineTest {

    @Test
    @DisplayName("Verify QuizGenerator produces 20 balanced questions for all 8 career tracks")
    void testQuizGenerationForAll8Careers() {
        QuizGenerator generator = new QuizGenerator();
        QuizBlueprintRepository bpRepo = QuizBlueprintRepository.getInstance();

        List<String> careers = List.of(
                "Cybersecurity",
                "AI / Machine Learning",
                "AI Security",
                "Quantum Computing",
                "Software Engineering",
                "Data Science",
                "Cloud / DevOps",
                "Web Development"
        );

        for (String career : careers) {
            List<QuizQuestion> quiz = generator.generateQuiz(career);
            assertNotNull(quiz);
            assertEquals(20, quiz.size(), "Quiz for " + career + " must have exactly 20 questions");

            // Check no duplicate IDs
            Set<String> ids = new HashSet<>();
            Map<String, Integer> skillCounts = new HashMap<>();

            for (QuizQuestion qq : quiz) {
                String id = qq.getQuestion().getQuestionId();
                assertFalse(ids.contains(id), "Duplicate question ID found: " + id);
                ids.add(id);

                assertEquals(career, qq.getQuestion().getCareerTrack(), "Question must belong to selected career");
                skillCounts.merge(qq.getQuestion().getSkill(), 1, Integer::sum);

                // Check 4 answer choices
                List<AnswerOption> options = qq.getShuffledOptions();
                assertEquals(4, options.size(), "Each question must have 4 options");

                // Verify exactly 1 option is marked correct
                long correctCount = options.stream().filter(AnswerOption::isCorrect).count();
                assertEquals(1, correctCount, "Exactly one option must be marked correct");

                // Verify correctOptionIndex points to the correct option
                assertTrue(options.get(qq.getCorrectOptionIndex()).isCorrect());
            }

            // Check that skill distribution matches blueprint
            Map<String, Integer> expectedBp = bpRepo.getBlueprintForCareer(career);
            assertEquals(expectedBp.size(), skillCounts.size(), "Must match skill count in blueprint for " + career);
            for (Map.Entry<String, Integer> bpEntry : expectedBp.entrySet()) {
                assertEquals(bpEntry.getValue(), skillCounts.get(bpEntry.getKey()),
                        "Quota mismatch for " + career + " -> " + bpEntry.getKey());
            }
        }
    }

    @Test
    @DisplayName("Verify randomization of questions and options across multiple attempts")
    void testRandomizationAcrossAttempts() {
        QuizGenerator generator = new QuizGenerator();
        String career = "Cybersecurity";

        List<QuizQuestion> attempt1 = generator.generateQuiz(career);
        List<QuizQuestion> attempt2 = generator.generateQuiz(career);

        assertEquals(20, attempt1.size());
        assertEquals(20, attempt2.size());

        // Extract IDs in order
        List<String> ids1 = attempt1.stream().map(q -> q.getQuestion().getQuestionId()).toList();
        List<String> ids2 = attempt2.stream().map(q -> q.getQuestion().getQuestionId()).toList();

        // While there is a non-zero probability they are identical, with 25 choose 20 and shuffling,
        // it is statistically virtually impossible that order and selected pool are identical
        boolean different = !ids1.equals(ids2);
        assertTrue(different, "Subsequent attempts should randomize selection and order");

        // Verify correct answer remains correct in both attempts
        for (QuizQuestion qq : attempt1) {
            assertTrue(qq.getShuffledOptions().get(qq.getCorrectOptionIndex()).isCorrect());
        }
        for (QuizQuestion qq : attempt2) {
            assertTrue(qq.getShuffledOptions().get(qq.getCorrectOptionIndex()).isCorrect());
        }
    }

    @Test
    @DisplayName("Verify QuizEngine answer preservation, navigation, and validation")
    void testQuizEngineNavigationAndPreservation() {
        QuizGenerator generator = new QuizGenerator();
        List<QuizQuestion> questions = generator.generateQuiz("Cybersecurity");
        QuizEngine engine = new QuizEngine("Alex Morgan", "Cybersecurity", questions);

        assertEquals(20, engine.getQuestionCount());
        assertFalse(engine.areAllQuestionsAnswered());
        assertEquals(20, engine.getUnansweredQuestionIndices().size());

        // Answering question 0
        assertFalse(engine.isQuestionAnswered(0));
        engine.recordAnswer(0, 1);
        assertTrue(engine.isQuestionAnswered(0));
        assertEquals(1, engine.getRecordedAnswer(0));

        // Answering question 1
        engine.recordAnswer(1, 2);
        assertEquals(2, engine.getRecordedAnswer(1));

        // Navigating backwards: check question 0 answer is preserved
        assertEquals(1, engine.getRecordedAnswer(0));

        // Changing answer on question 0
        engine.recordAnswer(0, 3);
        assertEquals(3, engine.getRecordedAnswer(0));

        // Attempting to evaluate before finishing all 20 questions must throw exception
        assertThrows(IllegalStateException.class, engine::evaluateQuiz);
    }

    @Test
    @DisplayName("Verify QuizEngine evaluation: 100% all correct")
    void testQuizEngineAllCorrectScoring() {
        QuizGenerator generator = new QuizGenerator();
        List<QuizQuestion> questions = generator.generateQuiz("Cybersecurity");
        QuizEngine engine = new QuizEngine("Alex Morgan", "Cybersecurity", questions);

        // Answer all correctly
        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion qq = engine.getQuestion(i);
            engine.recordAnswer(i, qq.getCorrectOptionIndex());
        }

        assertTrue(engine.areAllQuestionsAnswered());
        QuizResult result = engine.evaluateQuiz();

        assertEquals(20, result.getCorrectAnswers());
        assertEquals(20, result.getTotalQuestions());
        assertEquals(100.0, result.getOverallScore(), 0.001);
        assertEquals("Strong Demonstrated Competency", result.getPerformanceTier());

        // All skills should be 100% and Strong
        for (SkillResult sr : result.getSkillProfile().getSkillResults()) {
            assertEquals(100.0, sr.getScorePercentage(), 0.001);
            assertEquals("Strong", sr.getClassification());
        }

        // Target career fit should be ~100%
        CareerFit targetFit = result.getTargetCareerFit();
        assertNotNull(targetFit);
        assertEquals(100.0, targetFit.getFitScore(), 1.0);
    }

    @Test
    @DisplayName("Verify QuizEngine evaluation: 0% all incorrect")
    void testQuizEngineAllIncorrectScoring() {
        QuizGenerator generator = new QuizGenerator();
        List<QuizQuestion> questions = generator.generateQuiz("Cybersecurity");
        QuizEngine engine = new QuizEngine("Alex Morgan", "Cybersecurity", questions);

        // Answer all incorrectly
        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion qq = engine.getQuestion(i);
            int incorrectIdx = (qq.getCorrectOptionIndex() + 1) % 4;
            engine.recordAnswer(i, incorrectIdx);
        }

        assertTrue(engine.areAllQuestionsAnswered());
        QuizResult result = engine.evaluateQuiz();

        assertEquals(0, result.getCorrectAnswers());
        assertEquals(0.0, result.getOverallScore(), 0.001);
        assertEquals("Needs Foundational Improvement", result.getPerformanceTier());

        for (SkillResult sr : result.getSkillProfile().getSkillResults()) {
            assertEquals(0.0, sr.getScorePercentage(), 0.001);
            assertEquals("Needs Improvement", sr.getClassification());
        }

        CareerFit targetFit = result.getTargetCareerFit();
        assertNotNull(targetFit);
        assertEquals(0.0, targetFit.getFitScore(), 0.001);
    }

    @Test
    @DisplayName("Verify Cross-Career Ranking and explicit unassessed skill handling")
    void testCrossCareerRanking() {
        QuizGenerator generator = new QuizGenerator();
        List<QuizQuestion> questions = generator.generateQuiz("Cybersecurity");
        QuizEngine engine = new QuizEngine("Alex Morgan", "Cybersecurity", questions);

        // Answer all correctly for Cybersecurity
        for (int i = 0; i < questions.size(); i++) {
            engine.recordAnswer(i, engine.getQuestion(i).getCorrectOptionIndex());
        }

        QuizResult result = engine.evaluateQuiz();
        List<CareerFit> rankings = result.getCareerRankings();

        assertEquals(8, rankings.size(), "Must rank all 8 career tracks");

        // Verify sorted descending
        for (int i = 0; i < rankings.size() - 1; i++) {
            assertTrue(rankings.get(i).getFitScore() >= rankings.get(i + 1).getFitScore(),
                    "Rankings must be sorted descending by fit score");
        }

        // Cybersecurity should be near 100%
        CareerFit cyber = rankings.stream().filter(cf -> cf.getCareerTrack().equals("Cybersecurity")).findFirst().orElseThrow();
        assertEquals(100.0, cyber.getFitScore(), 1.0);
        assertEquals(6, cyber.getAssessedSkillCount());
        assertEquals(6, cyber.getTotalRequiredSkillCount());

        // AI Security shares some skills with Cybersecurity (Fundamentals, Networking, Linux, Python = 4 out of 8)
        // Its fit should reflect demonstrated skills but unassessed skills (ML, Deep Learning, Adversarial, etc.) must be 0%
        CareerFit aiSec = rankings.stream().filter(cf -> cf.getCareerTrack().equals("AI Security")).findFirst().orElseThrow();
        assertEquals(4, aiSec.getAssessedSkillCount());
        assertEquals(8, aiSec.getTotalRequiredSkillCount());
        // 4 skills * 0.125 * 100 = 50%
        assertEquals(50.0, aiSec.getFitScore(), 1.0);
    }
}
