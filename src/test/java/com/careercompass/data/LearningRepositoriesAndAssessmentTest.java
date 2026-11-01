package com.careercompass.data;

import com.careercompass.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class LearningRepositoriesAndAssessmentTest {

    private WeeklyAssessmentRepository weeklyRepo;
    private CourseRepository courseRepo;
    private CertificationRepository certRepo;
    private WeeklyAssessmentEngine assessmentEngine;
    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        weeklyRepo = WeeklyAssessmentRepository.getInstance();
        courseRepo = CourseRepository.getInstance();
        certRepo = CertificationRepository.getInstance();
        assessmentEngine = new WeeklyAssessmentEngine(weeklyRepo);
        recommendationService = new RecommendationService(courseRepo, certRepo);
        AppState.getInstance().reset();
    }

    @Test
    @DisplayName("Verify WeeklyAssessmentRepository loads and strictly validates 930 questions across all milestones")
    void testWeeklyAssessmentRepositoryValidationAndLoading() {
        assertNotNull(weeklyRepo);
        assertEquals(930, weeklyRepo.getTotalQuestionsCount(), "Must load exactly 930 questions across 49 milestones and 186 weeks");

        List<String> validTracks = CareerWeightsRepository.getInstance().getAllCareerTracks();
        assertEquals(8, validTracks.size());

        for (String track : validTracks) {
            List<String> skills = CareerWeightsRepository.getInstance().getSkillsForCareer(track);
            for (String skill : skills) {
                // Must be able to generate an assessment of exactly 5 questions for week 1
                WeeklyAssessment assessment = weeklyRepo.generateAssessment(track, skill, 1);
                assertNotNull(assessment);
                assertEquals(5, assessment.getQuestionCount(), "Assessment must have exactly 5 questions");
                assertEquals(track, assessment.getCareerTrack());
                assertEquals(skill, assessment.getSkill());

                for (WeeklyAssessmentQuestion q : assessment.getQuestions()) {
                    assertNotNull(q.getAssessmentId());
                    assertFalse(q.getAssessmentId().isEmpty());
                    assertTrue(List.of("A", "B", "C", "D").contains(q.getCorrectOption()));
                    assertNotNull(q.getExplanation());
                    assertFalse(q.getExplanation().isEmpty());
                    assertNotNull(q.getCorrectAnswerText());
                    assertFalse(q.getCorrectAnswerText().isEmpty());
                }
            }
        }
    }

    @Test
    @DisplayName("Verify option randomization preserves the correct answer text mathematically")
    void testOptionRandomizationPreservesCorrectness() {
        WeeklyAssessmentQuestion original = new WeeklyAssessmentQuestion(
                "TEST-001", "Cybersecurity", "Linux", "Foundation", 1, 1,
                "What command lists directory contents?",
                "ls", "cd", "rm", "pwd", "A", "ls lists directory contents"
        );

        String originalCorrectText = original.getCorrectAnswerText();
        assertEquals("ls", originalCorrectText);

        // Run multiple randomizations and verify correctness is preserved in 100% of cases
        for (int i = 0; i < 50; i++) {
            WeeklyAssessmentQuestion randomized = original.withRandomizedOptions();
            assertNotNull(randomized);
            assertEquals(originalCorrectText, randomized.getCorrectAnswerText(),
                    "Correct answer text must remain 'ls' regardless of randomized option slot");
            assertTrue(List.of("A", "B", "C", "D").contains(randomized.getCorrectOption()));
        }
    }

    @Test
    @DisplayName("Verify CourseRepository loads, validates URLs, and retrieves skill-aligned courses")
    void testCourseRepositoryValidation() {
        assertNotNull(courseRepo);
        List<CourseRecommendation> all = courseRepo.getAllCourses();
        assertFalse(all.isEmpty(), "Courses should not be empty");
        assertTrue(all.size() >= 100, "Should have at least 100 courses loaded");

        Set<String> ids = new HashSet<>();
        for (CourseRecommendation c : all) {
            assertTrue(ids.add(c.getCourseId()), "Course ID must be unique: " + c.getCourseId());
            assertNotNull(c.getCourseName());
            assertNotNull(c.getProvider());
            assertNotNull(c.getCareerTrack());
            assertNotNull(c.getSkill());
            assertNotNull(c.getLevel());
            assertNotNull(c.getOfficialUrl());
            assertTrue(c.getOfficialUrl().startsWith("http://") || c.getOfficialUrl().startsWith("https://"),
                    "URL must start with http/https: " + c.getOfficialUrl());
        }

        List<CourseRecommendation> cyberLinux = courseRepo.getCoursesForSkill("Cybersecurity", "Linux");
        assertFalse(cyberLinux.isEmpty(), "Should have courses for Cybersecurity -> Linux");
        for (CourseRecommendation c : cyberLinux) {
            assertEquals("Cybersecurity", c.getCareerTrack());
            assertEquals("Linux", c.getSkill());
        }
    }

    @Test
    @DisplayName("Verify CertificationRepository loads, validates URLs, and retrieves skill-aligned certifications")
    void testCertificationRepositoryValidation() {
        assertNotNull(certRepo);
        List<CertificationRecommendation> all = certRepo.getAllCertifications();
        assertFalse(all.isEmpty(), "Certifications should not be empty");
        assertTrue(all.size() >= 60, "Should have at least 60 certifications loaded");

        Set<String> ids = new HashSet<>();
        for (CertificationRecommendation cert : all) {
            assertTrue(ids.add(cert.getCertificationId()), "Certification ID must be unique: " + cert.getCertificationId());
            assertNotNull(cert.getCertificationName());
            assertNotNull(cert.getProvider());
            assertNotNull(cert.getCareerTrack());
            assertNotNull(cert.getSkill());
            assertNotNull(cert.getLevel());
            assertNotNull(cert.getOfficialUrl());
            assertTrue(cert.getOfficialUrl().startsWith("http://") || cert.getOfficialUrl().startsWith("https://"),
                    "URL must start with http/https: " + cert.getOfficialUrl());
        }

        List<CertificationRecommendation> cyberSec = certRepo.getCertificationsForSkill("Cybersecurity", "Cybersecurity Fundamentals");
        assertFalse(cyberSec.isEmpty(), "Should have certifications for Cybersecurity Fundamentals");
        for (CertificationRecommendation cert : cyberSec) {
            assertEquals("Cybersecurity", cert.getCareerTrack());
            assertEquals("Cybersecurity Fundamentals", cert.getSkill());
        }
    }

    @Test
    @DisplayName("Verify WeeklyAssessmentEngine scoring rules: >= 80% is Pass, < 80% is Needs Review")
    void testAssessmentGradingThresholds() {
        WeeklyAssessment assessment = weeklyRepo.generateAssessment("Cybersecurity", "Cybersecurity Fundamentals", 1);
        assertEquals(5, assessment.getQuestionCount());

        List<WeeklyAssessmentQuestion> questions = assessment.getQuestions();

        // Case 1: 5 out of 5 correct (100% -> Pass)
        Map<String, String> answers100 = new HashMap<>();
        for (WeeklyAssessmentQuestion q : questions) {
            answers100.put(q.getAssessmentId(), q.getCorrectOption());
        }
        WeeklyAssessmentResult res100 = assessmentEngine.gradeAssessment(assessment, answers100);
        assertEquals(5, res100.getCorrectCount());
        assertEquals(100.0, res100.getScorePercentage());
        assertTrue(res100.isPassed(), "100% must be Pass");
        assertEquals("Pass", res100.getStatusDescription());
        assertTrue(AppState.getInstance().getWeeklyProgressTracker().isWeekPassed("Cybersecurity", "Cybersecurity Fundamentals", 1));

        // Case 2: 4 out of 5 correct (80% -> Pass)
        Map<String, String> answers80 = new HashMap<>();
        for (int i = 0; i < 4; i++) {
            answers80.put(questions.get(i).getAssessmentId(), questions.get(i).getCorrectOption());
        }
        // 5th question is wrong
        String wrongOpt = questions.get(4).getCorrectOption().equals("A") ? "B" : "A";
        answers80.put(questions.get(4).getAssessmentId(), wrongOpt);

        WeeklyAssessmentResult res80 = assessmentEngine.gradeAssessment(assessment, answers80);
        assertEquals(4, res80.getCorrectCount());
        assertEquals(80.0, res80.getScorePercentage());
        assertTrue(res80.isPassed(), "80% must be Pass");

        // Case 3: 3 out of 5 correct (60% -> Needs Review)
        Map<String, String> answers60 = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            answers60.put(questions.get(i).getAssessmentId(), questions.get(i).getCorrectOption());
        }
        answers60.put(questions.get(3).getAssessmentId(), questions.get(3).getCorrectOption().equals("A") ? "B" : "A");
        answers60.put(questions.get(4).getAssessmentId(), questions.get(4).getCorrectOption().equals("A") ? "B" : "A");

        WeeklyAssessmentResult res60 = assessmentEngine.gradeAssessment(assessment, answers60);
        assertEquals(3, res60.getCorrectCount());
        assertEquals(60.0, res60.getScorePercentage());
        assertFalse(res60.isPassed(), "60% must be Needs Review");
        assertEquals("Needs Review", res60.getStatusDescription());

        // Case 4: 0 out of 5 correct (0% -> Needs Review)
        Map<String, String> answers0 = new HashMap<>();
        for (WeeklyAssessmentQuestion q : questions) {
            String wrong = q.getCorrectOption().equals("A") ? "B" : "A";
            answers0.put(q.getAssessmentId(), wrong);
        }
        WeeklyAssessmentResult res0 = assessmentEngine.gradeAssessment(assessment, answers0);
        assertEquals(0, res0.getCorrectCount());
        assertEquals(0.0, res0.getScorePercentage());
        assertFalse(res0.isPassed(), "0% must be Needs Review");

        // Verify reviews contain non-empty explanations
        assertEquals(5, res0.getReviews().size());
        for (WeeklyAssessmentResult.QuestionReview r : res0.getReviews()) {
            assertNotNull(r.getExplanation());
            assertFalse(r.getExplanation().isEmpty());
            assertFalse(r.isCorrect());
        }
    }

    @Test
    @DisplayName("Verify RecommendationService prioritizes active learning skill and gap magnitude")
    void testRecommendationServiceSkillAlignment() {
        Map<String, Double> scores = new HashMap<>();
        scores.put("Linux", 40.0);           // Priority Gap (60% deficit)
        scores.put("Networking", 45.0);      // Priority Gap (55% deficit)
        scores.put("Python", 80.0);          // Mastered (0% deficit)
        scores.put("Web Security", 35.0);    // Priority Gap (65% deficit)
        scores.put("Cryptography", 75.0);    // Developing
        scores.put("Cybersecurity Fundamentals", 60.0); // Developing

        PersonalizedRoadmapEngine engine = new PersonalizedRoadmapEngine();
        PersonalizedRoadmap roadmap = engine.generateRoadmap(scores, "Cybersecurity");

        // Scenario 1: Active learning skill is "Linux"
        List<CourseRecommendation> recsWithLinuxActive = recommendationService.getRecommendedCourses(
                "Cybersecurity", scores, "Linux", roadmap
        );
        assertFalse(recsWithLinuxActive.isEmpty());
        // The very first course recommendation must be for the active skill "Linux"
        assertEquals("Linux", recsWithLinuxActive.get(0).getSkill(),
                "Active learning skill 'Linux' must be prioritized first in course recommendations");

        // Scenario 2: Active learning skill is "Web Security"
        List<CourseRecommendation> recsWithWebSecActive = recommendationService.getRecommendedCourses(
                "Cybersecurity", scores, "Web Security", roadmap
        );
        assertEquals("Web Security", recsWithWebSecActive.get(0).getSkill(),
                "Active learning skill 'Web Security' must be prioritized first in course recommendations");

        // Verify certifications also prioritize active skill
        List<CertificationRecommendation> certRecs = recommendationService.getRecommendedCertifications(
                "Cybersecurity", scores, "Linux", roadmap
        );
        assertFalse(certRecs.isEmpty());
        assertEquals("Linux", certRecs.get(0).getSkill(),
                "Active learning skill 'Linux' must be prioritized first in certification recommendations");
    }

    @Test
    @DisplayName("Verify WeeklyProgressTracker calculates due dates and correctly identifies overdue assessments")
    void testWeeklyProgressTrackerDueDatesAndReminders() {
        WeeklyProgressTracker tracker = new WeeklyProgressTracker();
        LocalDate start = LocalDate.of(2026, 1, 1);
        tracker.setEnrollmentDate(start);

        // Week 1 due date is start + 7 days = 2026-01-08
        LocalDate week1Due = tracker.getDueDate(1);
        assertEquals(LocalDate.of(2026, 1, 8), week1Due);

        // Week 2 due date is start + 14 days = 2026-01-15
        LocalDate week2Due = tracker.getDueDate(2);
        assertEquals(LocalDate.of(2026, 1, 15), week2Due);

        // Week 1 not passed yet
        assertFalse(tracker.isWeekPassed("Cybersecurity", "Linux", 1));

        // When week is passed, it is no longer overdue
        WeeklyAssessmentResult passResult = new WeeklyAssessmentResult(
                "Cybersecurity", "Linux", 1, 5, 5, Collections.emptyList()
        );
        tracker.recordResult(passResult);

        assertTrue(tracker.isWeekPassed("Cybersecurity", "Linux", 1));
        assertFalse(tracker.isWeekOverdue(1, "Cybersecurity", "Linux", 1));
    }
}
