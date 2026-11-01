package com.careercompass.ui;

import com.careercompass.data.PersonalizedRoadmapEngine;
import com.careercompass.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RoadmapScreenAndNavigationTest {

    @BeforeEach
    void setUp() {
        AppState.getInstance().reset();
    }

    @Test
    @DisplayName("Verify full 5-step navigation sequence in SceneManager")
    void testNavigationSteps() {
        SceneManager.Screen[] screens = SceneManager.Screen.values();
        assertEquals(5, screens.length, "Flow must have exactly 5 sequential screens");

        assertEquals(SceneManager.Screen.PROFILE, screens[0]);
        assertEquals(1, screens[0].getStepNumber());
        assertEquals("Student Profile", screens[0].getTitle());

        assertEquals(SceneManager.Screen.QUIZ, screens[1]);
        assertEquals(2, screens[1].getStepNumber());
        assertEquals("Objective Quiz", screens[1].getTitle());

        assertEquals(SceneManager.Screen.RESULTS, screens[2]);
        assertEquals(3, screens[2].getStepNumber());
        assertEquals("Quiz Results & Skills", screens[2].getTitle());

        assertEquals(SceneManager.Screen.CAREER_FIT, screens[3]);
        assertEquals(4, screens[3].getStepNumber());
        assertEquals("Career Fit & Ranking", screens[3].getTitle());

        assertEquals(SceneManager.Screen.ROADMAP, screens[4]);
        assertEquals(5, screens[4].getStepNumber());
        assertEquals("Personalized Roadmap", screens[4].getTitle());
        assertEquals("/com/careercompass/view/roadmap-view.fxml", screens[4].getFxmlPath());
    }

    @Test
    @DisplayName("Verify FXML view resources exist on classpath")
    void testFxmlResourcesExist() {
        for (SceneManager.Screen s : SceneManager.Screen.values()) {
            InputStream is = getClass().getResourceAsStream(s.getFxmlPath());
            assertNotNull(is, "FXML resource must exist on classpath: " + s.getFxmlPath());
        }
    }

    @Test
    @DisplayName("Verify target career, skill scores, and personalization in AppState")
    void testAppStatePersonalizationFlow() {
        AppState state = AppState.getInstance();
        Student student = new Student("Alex Rivera", "Undergraduate", "Cybersecurity", "2026");
        state.setCurrentStudent(student);

        // Case A simulation: Demonstrated high Linux and foundational skills
        List<SkillResult> skillResultsA = List.of(
                new SkillResult("Linux", 9, 10), // 90%
                new SkillResult("Networking", 8, 10), // 80%
                new SkillResult("Python", 7, 10), // 70%
                new SkillResult("Web Security", 5, 10), // 50%
                new SkillResult("Cryptography", 8, 10), // 80%
                new SkillResult("Cybersecurity Fundamentals", 8, 10) // 80%
        );

        SkillProfile profileA = new SkillProfile("Cybersecurity", skillResultsA);
        CareerFit targetFitA = new CareerFit("Cybersecurity", 78.5, 6, 6, true, java.util.Collections.emptyMap());
        QuizResult quizResultA = new QuizResult("Alex Rivera", "Cybersecurity", 16, 20, profileA, List.of(targetFitA), java.util.Collections.emptyList());
        state.setLatestQuizResult(quizResultA);

        // Target career carried through
        assertEquals("Cybersecurity", state.getCurrentStudent().getTargetCareer());
        assertEquals("Cybersecurity", state.getLatestQuizResult().getSelectedCareerTrack());

        PersonalizedRoadmap roadmapA = state.generatePersonalizedRoadmap();
        assertNotNull(roadmapA);
        assertEquals("Cybersecurity", roadmapA.getCareerTrack());

        // Mastered skills verified: Linux, Networking, Python, Cryptography, Fundamentals
        assertEquals(5, roadmapA.getMasteredCount());
        assertTrue(roadmapA.getMasteredMilestones().stream().anyMatch(m -> m.getSkill().equals("Linux")));

        // Linux must NOT be in active learning path
        assertFalse(roadmapA.hasSkillGap("Linux"), "Mastered Linux (90 >= 70) must NOT be in active learning path");

        // Exactly 1 gap: Web Security (50 < 75)
        assertEquals(1, roadmapA.getGapCount());
        assertTrue(roadmapA.hasSkillGap("Web Security"));
        assertEquals(RoadmapMilestone.MilestoneStatus.READY_TO_LEARN, roadmapA.getMilestone("Web Security").getStatus());

        // Now simulate Case B with same career but lower foundational scores
        List<SkillResult> skillResultsB = List.of(
                new SkillResult("Linux", 4, 10), // 40%
                new SkillResult("Networking", 9, 20), // 45%
                new SkillResult("Python", 8, 10), // 80%
                new SkillResult("Web Security", 7, 20), // 35%
                new SkillResult("Cryptography", 15, 20), // 75%
                new SkillResult("Cybersecurity Fundamentals", 6, 10) // 60%
        );

        SkillProfile profileB = new SkillProfile("Cybersecurity", skillResultsB);
        CareerFit targetFitB = new CareerFit("Cybersecurity", 52.0, 6, 6, true, java.util.Collections.emptyMap());
        QuizResult quizResultB = new QuizResult("Alex Rivera", "Cybersecurity", 10, 20, profileB, List.of(targetFitB), java.util.Collections.emptyList());
        state.setLatestQuizResult(quizResultB);

        PersonalizedRoadmap roadmapB = state.generatePersonalizedRoadmap();
        assertNotNull(roadmapB);

        // Roadmaps MUST NOT be identical
        assertNotEquals(roadmapA.getGapCount(), roadmapB.getGapCount());
        assertEquals(4, roadmapB.getGapCount());
        assertEquals(2, roadmapB.getMasteredCount());

        // In Case B: Linux (40 < 70) IS in active learning path
        assertTrue(roadmapB.hasSkillGap("Linux"), "Low Linux (40 < 70) MUST be in active learning path");

        // In Case B: Web Security is LOCKED behind unmet Networking and Fundamentals prerequisites
        RoadmapMilestone webSecB = roadmapB.getMilestone("Web Security");
        assertEquals(RoadmapMilestone.MilestoneStatus.LOCKED_PREREQUISITE, webSecB.getStatus());
        assertTrue(webSecB.getUnmetPrerequisites().contains("Networking"));
        assertTrue(webSecB.getUnmetPrerequisites().contains("Cybersecurity Fundamentals"));
    }

    @Test
    @DisplayName("Verify style.css includes high-contrast dark text styling for Weekly Assessment radio options")
    void testWeeklyAssessmentRadioOptionStyling() throws Exception {
        InputStream is = getClass().getResourceAsStream("/com/careercompass/styles/style.css");
        assertNotNull(is, "style.css must exist on classpath");

        String cssContent = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(cssContent.contains(".assessment-radio-option"),
                "style.css must contain .assessment-radio-option class");
        assertTrue(cssContent.contains("-fx-text-fill: #1D1E3A"),
                "style.css must define dark text fill (#1D1E3A) for assessment radio options");
        assertTrue(cssContent.contains(".assessment-radio-option .text"),
                "style.css must define .text fill for inner JavaFX Text nodes in radio options");
        assertTrue(cssContent.contains(".assessment-radio-option:selected"),
                "style.css must define distinct selected styling for radio options");
        assertTrue(cssContent.contains(".dialog-pane"),
                "style.css must style dialog pane with clean light background");
    }

    @Test
    @DisplayName("Verify official CareerCompass AI logo and emblem assets exist on classpath")
    void testHeaderLogoResourcesExistOnClasspath() throws Exception {
        InputStream fullLogo = getClass().getResourceAsStream("/com/careercompass/images/careercompass-logo.png");
        assertNotNull(fullLogo, "Full CareerCompass AI logo asset must exist on classpath");
        assertTrue(fullLogo.readAllBytes().length > 10000, "Full logo image must be valid and non-empty");

        InputStream emblem = getClass().getResourceAsStream("/com/careercompass/images/careercompass-emblem.png");
        assertNotNull(emblem, "Cropped CareerCompass AI header emblem asset must exist on classpath");
        assertTrue(emblem.readAllBytes().length > 5000, "Emblem image must be valid and non-empty");
    }

    @Test
    @DisplayName("Verify style.css contains window controls and responsive header styling rules")
    void testWindowControlsAndHeaderStylingInCss() throws Exception {
        InputStream is = getClass().getResourceAsStream("/com/careercompass/styles/style.css");
        assertNotNull(is, "style.css must exist on classpath");

        String css = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(css.contains(".header-logo-view"), "style.css must contain .header-logo-view");
        assertTrue(css.contains(".window-controls-box"), "style.css must contain .window-controls-box");
        assertTrue(css.contains(".window-control-btn"), "style.css must contain .window-control-btn");
        assertTrue(css.contains(".window-control-close"), "style.css must contain .window-control-close");
        assertTrue(css.contains(".step-button-compact"), "style.css must contain .step-button-compact");
    }

    @Test
    @DisplayName("Verify SceneManager.Screen short and compact titles for responsive display")
    void testResponsiveScreenTitles() {
        for (SceneManager.Screen s : SceneManager.Screen.values()) {
            assertNotNull(s.getTitle(), "Title must not be null");
            assertNotNull(s.getShortTitle(), "Short title must not be null");
            assertNotNull(s.getCompactTitle(), "Compact title must not be null");
            assertTrue(s.getShortTitle().length() <= s.getTitle().length(),
                    "Short title should be less than or equal to full title length");
            assertTrue(s.getCompactTitle().length() <= s.getShortTitle().length(),
                    "Compact title should be less than or equal to short title length");
        }

        assertEquals("Profile", SceneManager.Screen.PROFILE.getShortTitle());
        assertEquals("Quiz", SceneManager.Screen.QUIZ.getShortTitle());
        assertEquals("Results", SceneManager.Screen.RESULTS.getShortTitle());
        assertEquals("Career Fit", SceneManager.Screen.CAREER_FIT.getShortTitle());
        assertEquals("Fit", SceneManager.Screen.CAREER_FIT.getCompactTitle());
        assertEquals("Roadmap", SceneManager.Screen.ROADMAP.getShortTitle());
    }
}
