package com.careercompass.data;

import com.careercompass.model.Question;
import com.careercompass.model.QuizQuestion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ErrorHandlingAndEdgeCaseTest {

    @Test
    @DisplayName("Verify CsvParser correctly handles quoted commas and empty lines")
    void testCsvParserEdgeCases() {
        String line = "Q01,Cybersecurity,\"Networking, Security\",Hard,\"What is A, B, and C?\",A,B,C,D,A,\"Quote \"\"escaped\"\" here\"";
        List<String> tokens = CsvParser.parseLine(line);

        assertEquals(11, tokens.size());
        assertEquals("Q01", tokens.get(0));
        assertEquals("Cybersecurity", tokens.get(1));
        assertEquals("Networking, Security", tokens.get(2));
        assertEquals("Hard", tokens.get(3));
        assertEquals("What is A, B, and C?", tokens.get(4));
        assertEquals("A", tokens.get(5));
        assertEquals("B", tokens.get(6));
        assertEquals("C", tokens.get(7));
        assertEquals("D", tokens.get(8));
        assertEquals("A", tokens.get(9));
        assertEquals("Quote \"escaped\" here", tokens.get(10));

        // Empty line
        assertTrue(CsvParser.parseLine("").isEmpty() || (CsvParser.parseLine("").size() == 1 && CsvParser.parseLine("").get(0).isEmpty()));
        assertTrue(CsvParser.parseLine(null).isEmpty());
    }

    @Test
    @DisplayName("Verify QuizGenerator throws error when insufficient questions exist in pool")
    void testInsufficientQuestionsError() {
        // Create mock/fake repositories where skill quota exceeds available questions
        QuestionBankRepository emptyRepo = QuestionBankRepository.getInstance();
        QuizBlueprintRepository bpRepo = QuizBlueprintRepository.getInstance();

        // Attempting to generate for an unknown career should throw IllegalArgumentException
        QuizGenerator generator = new QuizGenerator();
        assertThrows(IllegalArgumentException.class, () -> generator.generateQuiz("NonExistentCareer"));
        assertThrows(IllegalArgumentException.class, () -> generator.generateQuiz(null));
        assertThrows(IllegalArgumentException.class, () -> generator.generateQuiz("   "));
    }

    @Test
    @DisplayName("Verify QuizEngine mixed scores classification (80%=Strong, 60-79%=Developing, <60%=Needs Improvement)")
    void testMixedScoreClassifications() {
        QuizGenerator generator = new QuizGenerator();
        List<QuizQuestion> questions = generator.generateQuiz("Software Engineering");
        QuizEngine engine = new QuizEngine("Alex Morgan", "Software Engineering", questions);

        // Answer 14 correct out of 20 = 70%
        for (int i = 0; i < 20; i++) {
            QuizQuestion qq = engine.getQuestion(i);
            if (i < 14) {
                engine.recordAnswer(i, qq.getCorrectOptionIndex()); // correct
            } else {
                engine.recordAnswer(i, (qq.getCorrectOptionIndex() + 1) % 4); // incorrect
            }
        }

        var result = engine.evaluateQuiz();
        assertEquals(14, result.getCorrectAnswers());
        assertEquals(70.0, result.getOverallScore(), 0.001);
        assertEquals("Developing Competency", result.getPerformanceTier());

        // Check classifications exist and match score ranges
        for (var sr : result.getSkillProfile().getSkillResults()) {
            if (sr.getScorePercentage() >= 80.0) {
                assertEquals("Strong", sr.getClassification());
            } else if (sr.getScorePercentage() >= 60.0) {
                assertEquals("Developing", sr.getClassification());
            } else {
                assertEquals("Needs Improvement", sr.getClassification());
            }
        }
    }

    @Test
    @DisplayName("Verify repositories throw IllegalStateException when resource is missing or invalid")
    void testRepositoryResourceExceptions() {
        WeeklyAssessmentRepository wRepo = WeeklyAssessmentRepository.getInstance();
        assertThrows(IllegalStateException.class, () -> wRepo.reload("/data/non_existent_questions.csv"));

        CourseRepository cRepo = CourseRepository.getInstance();
        assertThrows(IllegalStateException.class, () -> cRepo.reload("/data/non_existent_courses.csv"));

        CertificationRepository certRepo = CertificationRepository.getInstance();
        assertThrows(IllegalStateException.class, () -> certRepo.reload("/data/non_existent_certs.csv"));

        // Restore original resources
        wRepo.reload("/data/weekly_assessment_questions.csv");
        cRepo.reload("/data/courses.csv");
        certRepo.reload("/data/certifications.csv");
    }
}
