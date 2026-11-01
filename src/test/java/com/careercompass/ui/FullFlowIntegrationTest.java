package com.careercompass.ui;

import com.careercompass.data.*;
import com.careercompass.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FullFlowIntegrationTest {

    @BeforeEach
    void setUp() {
        AppState.getInstance().reset();
    }

    @Test
    @DisplayName("Verify end-to-end integration: Profile -> Quiz -> Results -> Career Fit -> Roadmap -> Weekly Assessment Verification")
    void testEndToEndFlow() {
        AppState state = AppState.getInstance();

        // Step 1: Student Profile Creation
        Student student = new Student("Jordan Lee", "Undergraduate (B.S. CS)", "Cybersecurity", "2026");
        state.setCurrentStudent(student);
        assertEquals("Cybersecurity", state.getCurrentStudent().getTargetCareer());

        // Step 2: Start Objective 20-Question Quiz
        QuizEngine engine = state.startNewQuiz("Cybersecurity");
        assertNotNull(engine);
        assertEquals(20, engine.getQuestionCount());

        // Simulate taking the 20-question quiz with a known skill profile
        // Let's answer questions to create specific skill scores:
        for (int i = 0; i < 20; i++) {
            QuizQuestion q = engine.getQuestion(i);
            // Answer correctly for Linux, Networking, Fundamentals, Python; incorrectly for Web Security
            if ("Web Security".equalsIgnoreCase(q.getQuestion().getSkill())) {
                engine.recordAnswer(i, (q.getCorrectOptionIndex() + 1) % 4); // incorrect
            } else {
                engine.recordAnswer(i, q.getCorrectOptionIndex()); // correct
            }
        }

        // Step 3: Evaluate Quiz Results
        QuizResult quizResult = engine.evaluateQuiz();
        state.setLatestQuizResult(quizResult);
        assertNotNull(state.getLatestQuizResult());
        assertTrue(state.getLatestQuizResult().getOverallScore() > 60.0);

        // Verify SkillProfile has scores
        SkillProfile profile = quizResult.getSkillProfile();
        assertNotNull(profile);
        assertTrue(profile.getSkillScore("Web Security") < 50.0, "Web Security should have low score due to wrong answers");

        // Step 4: Career Fit Analysis
        List<CareerFit> rankings = quizResult.getCareerRankings();
        assertNotNull(rankings);
        assertFalse(rankings.isEmpty());
        assertEquals("Cybersecurity", quizResult.getSelectedCareerTrack());

        // Step 5: Personalized Roadmap Generation
        PersonalizedRoadmap roadmap = state.getLatestRoadmap();
        assertNotNull(roadmap);
        assertEquals("Cybersecurity", roadmap.getCareerTrack());

        // Web Security has a gap and should be in the roadmap
        assertTrue(roadmap.hasSkillGap("Web Security"));

        // Step 6: Weekly Assessment for the Active Roadmap Task
        WeeklyAssessmentRepository weeklyRepo = WeeklyAssessmentRepository.getInstance();
        WeeklyAssessmentEngine weeklyEngine = new WeeklyAssessmentEngine(weeklyRepo);

        // Generate weekly assessment for Web Security (Week 1)
        WeeklyAssessment weeklyQuiz = weeklyEngine.startAssessment("Cybersecurity", "Web Security", 1);
        assertNotNull(weeklyQuiz);
        assertEquals(5, weeklyQuiz.getQuestionCount());

        // Verify initially unverified
        assertFalse(state.getWeeklyProgressTracker().isWeekPassed("Cybersecurity", "Web Security", 1));

        // Submit 5 correct answers (100% -> Pass)
        Map<String, String> perfectAnswers = new HashMap<>();
        for (WeeklyAssessmentQuestion q : weeklyQuiz.getQuestions()) {
            perfectAnswers.put(q.getAssessmentId(), q.getCorrectOption());
        }

        WeeklyAssessmentResult weeklyResult = weeklyEngine.gradeAssessment(weeklyQuiz, perfectAnswers);
        assertTrue(weeklyResult.isPassed(), "100% score must be a Pass");
        assertEquals(5, weeklyResult.getCorrectCount());

        // Verify state is updated in the tracker
        assertTrue(state.getWeeklyProgressTracker().isWeekPassed("Cybersecurity", "Web Security", 1));
        assertEquals(100.0, state.getWeeklyProgressTracker().getResult("Cybersecurity", "Web Security", 1).getScorePercentage());

        // Step 7: Recommendations Verification
        RecommendationService recService = new RecommendationService();
        List<CourseRecommendation> recommendedCourses = recService.getRecommendedCourses(
                "Cybersecurity", profile.getSkillScores(), "Web Security", roadmap
        );
        assertFalse(recommendedCourses.isEmpty());
        assertEquals("Web Security", recommendedCourses.get(0).getSkill(),
                "Active skill 'Web Security' must be the #1 recommended course topic");

        List<CertificationRecommendation> recommendedCerts = recService.getRecommendedCertifications(
                "Cybersecurity", profile.getSkillScores(), "Web Security", roadmap
        );
        assertFalse(recommendedCerts.isEmpty());
        assertEquals("Web Security", recommendedCerts.get(0).getSkill(),
                "Active skill 'Web Security' must be the #1 recommended certification topic");
    }
}
