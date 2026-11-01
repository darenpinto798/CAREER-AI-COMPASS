package com.careercompass.data;

import com.careercompass.model.PersonalizedRoadmap;
import com.careercompass.model.RoadmapMilestone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PersonalizedRoadmapEngineTest {

    @Test
    @DisplayName("Verify roadmap_blueprint.csv is loaded from classpath resources, not local path")
    void testResourceLoading() {
        InputStream is = getClass().getResourceAsStream("/data/roadmap_blueprint.csv");
        assertNotNull(is, "roadmap_blueprint.csv must be accessible as a classpath resource at /data/roadmap_blueprint.csv");

        RoadmapBlueprintRepository repo = RoadmapBlueprintRepository.getInstance();
        assertNotNull(repo);
        assertEquals(8, repo.getCareerTracks().size(), "Must load blueprints for all 8 career tracks");
        assertEquals(49, repo.getTotalMilestones(), "Must contain 49 milestones across the 8 career tracks from CSV");
    }

    @Test
    @DisplayName("Verify Case A vs Case B roadmap generation, gap prioritization, and prerequisite locking")
    void testCaseAAndCaseB() {
        PersonalizedRoadmapEngine engine = new PersonalizedRoadmapEngine();

        // -------------------------------------------------------------
        // CASE A:
        // Career: Cybersecurity
        // Linux: 90, Networking: 80, Python: 70, Web Security: 50, Cryptography: 80, Cybersecurity Fundamentals: 80
        // -------------------------------------------------------------
        Map<String, Double> caseAScores = new HashMap<>();
        caseAScores.put("Linux", 90.0);
        caseAScores.put("Networking", 80.0);
        caseAScores.put("Python", 70.0);
        caseAScores.put("Web Security", 50.0);
        caseAScores.put("Cryptography", 80.0);
        caseAScores.put("Cybersecurity Fundamentals", 80.0);

        PersonalizedRoadmap roadmapA = engine.generateRoadmap(caseAScores, "Cybersecurity");

        // -------------------------------------------------------------
        // CASE B:
        // Career: Cybersecurity
        // Linux: 40, Networking: 45, Python: 80, Web Security: 35, Cryptography: 75, Cybersecurity Fundamentals: 60
        // -------------------------------------------------------------
        Map<String, Double> caseBScores = new HashMap<>();
        caseBScores.put("Linux", 40.0);
        caseBScores.put("Networking", 45.0);
        caseBScores.put("Python", 80.0);
        caseBScores.put("Web Security", 35.0);
        caseBScores.put("Cryptography", 75.0);
        caseBScores.put("Cybersecurity Fundamentals", 60.0);

        PersonalizedRoadmap roadmapB = engine.generateRoadmap(caseBScores, "Cybersecurity");

        // 1. Verify roadmaps are NOT identical
        assertNotEquals(roadmapA.getGapCount(), roadmapB.getGapCount(),
                "Case A and Case B must not have identical gap counts");

        List<String> activeSkillsA = roadmapA.getActiveLearningPath().stream().map(RoadmapMilestone::getSkill).toList();
        List<String> activeSkillsB = roadmapB.getActiveLearningPath().stream().map(RoadmapMilestone::getSkill).toList();
        assertNotEquals(activeSkillsA, activeSkillsB, "Case A and Case B active learning paths must not be identical");

        // 2. Specific Verification for Case A:
        // Linux score is 90 (target 70) -> must be MASTERED, NOT an unmet learning gap!
        RoadmapMilestone linuxA = roadmapA.getMilestone("Linux");
        assertNotNull(linuxA);
        assertEquals(RoadmapMilestone.MilestoneStatus.MASTERED, linuxA.getStatus(),
                "Case A: Linux (90 >= 70) must be MASTERED");
        assertFalse(linuxA.hasGap(), "Case A: Linux must NOT be treated as an unmet gap");
        assertFalse(roadmapA.hasSkillGap("Linux"),
                "Case A must not assign beginner Linux content to student with 90 proficiency");

        // Networking (80 >= 70), Python (70 >= 65), Cryptography (80 >= 70), Fundamentals (80 >= 70) are all MASTERED
        assertEquals(RoadmapMilestone.MilestoneStatus.MASTERED, roadmapA.getMilestone("Networking").getStatus());
        assertEquals(RoadmapMilestone.MilestoneStatus.MASTERED, roadmapA.getMilestone("Python").getStatus());
        assertEquals(RoadmapMilestone.MilestoneStatus.MASTERED, roadmapA.getMilestone("Cryptography").getStatus());
        assertEquals(RoadmapMilestone.MilestoneStatus.MASTERED, roadmapA.getMilestone("Cybersecurity Fundamentals").getStatus());

        // Exactly 1 skill gap in Case A: Web Security (50 < 75)
        assertEquals(1, roadmapA.getGapCount(), "Case A must have exactly 1 learning gap (Web Security)");
        assertEquals(5, roadmapA.getMasteredCount(), "Case A must have 5 mastered skills");

        // Web Security prerequisites in Case A: Networking (80) and Fundamentals (80) are BOTH satisfied
        RoadmapMilestone webSecA = roadmapA.getMilestone("Web Security");
        assertTrue(webSecA.isPrerequisitesMet(), "Case A: Web Security prerequisites must be satisfied");
        assertEquals(RoadmapMilestone.MilestoneStatus.READY_TO_LEARN, webSecA.getStatus(),
                "Case A: Web Security must be unlocked and READY_TO_LEARN");

        // 3. Specific Verification for Case B:
        // Linux score is 40 (target 70) -> GAP!
        RoadmapMilestone linuxB = roadmapB.getMilestone("Linux");
        assertNotNull(linuxB);
        assertTrue(linuxB.hasGap(), "Case B: Linux (40 < 70) must have a gap");
        assertEquals(RoadmapMilestone.MilestoneStatus.READY_TO_LEARN, linuxB.getStatus(),
                "Case B: Linux has no prerequisites and must be READY_TO_LEARN");

        // Networking: 45 (target 70) -> GAP, READY_TO_LEARN
        RoadmapMilestone netB = roadmapB.getMilestone("Networking");
        assertTrue(netB.hasGap(), "Case B: Networking (45 < 70) must have a gap");
        assertEquals(RoadmapMilestone.MilestoneStatus.READY_TO_LEARN, netB.getStatus());

        // Fundamentals: 60 (target 70) -> GAP, READY_TO_LEARN
        RoadmapMilestone fundB = roadmapB.getMilestone("Cybersecurity Fundamentals");
        assertTrue(fundB.hasGap(), "Case B: Fundamentals (60 < 70) must have a gap");
        assertEquals(RoadmapMilestone.MilestoneStatus.READY_TO_LEARN, fundB.getStatus());

        // Python (80 >= 65) and Cryptography (75 >= 70) are MASTERED in Case B
        assertFalse(roadmapB.hasSkillGap("Python"), "Case B: Python (80 >= 65) must not be an unmet gap");
        assertFalse(roadmapB.hasSkillGap("Cryptography"), "Case B: Cryptography (75 >= 70) must not be an unmet gap");

        // Web Security (35 < 75) in Case B has prerequisites: Networking (45 < 70) and Fundamentals (60 < 70)
        // Neither prerequisite is met! Therefore, Web Security MUST be LOCKED_PREREQUISITE!
        RoadmapMilestone webSecB = roadmapB.getMilestone("Web Security");
        assertFalse(webSecB.isPrerequisitesMet(), "Case B: Web Security prerequisites must NOT be met");
        assertEquals(RoadmapMilestone.MilestoneStatus.LOCKED_PREREQUISITE, webSecB.getStatus(),
                "Case B: Web Security must be LOCKED behind unmet foundational prerequisites");
        assertTrue(webSecB.getUnmetPrerequisites().contains("Networking"));
        assertTrue(webSecB.getUnmetPrerequisites().contains("Cybersecurity Fundamentals"));

        // Case B ready learning list gives Linux and foundational networking/fundamentals higher priority
        List<String> readySkillsB = roadmapB.getReadyMilestones().stream().map(RoadmapMilestone::getSkill).toList();
        assertTrue(readySkillsB.contains("Linux"), "Case B ready list must include Linux");
        assertTrue(readySkillsB.contains("Networking"), "Case B ready list must include Networking");
        assertTrue(readySkillsB.contains("Cybersecurity Fundamentals"), "Case B ready list must include Cybersecurity Fundamentals");

        // Locked list in Case B contains Web Security
        List<String> lockedSkillsB = roadmapB.getLockedMilestones().stream().map(RoadmapMilestone::getSkill).toList();
        assertTrue(lockedSkillsB.contains("Web Security"), "Case B locked list must include Web Security");
    }

    @Test
    @DisplayName("Verify roadmap is generated dynamically from roadmap_blueprint.csv across all 8 tracks")
    void testAll8TracksRoadmapGeneration() {
        PersonalizedRoadmapEngine engine = new PersonalizedRoadmapEngine();

        List<String> tracks = List.of(
                "Cybersecurity",
                "AI / Machine Learning",
                "AI Security",
                "Quantum Computing",
                "Software Engineering",
                "Data Science",
                "Cloud / DevOps",
                "Web Development"
        );

        for (String track : tracks) {
            // Generate roadmap with zero scores (initial state)
            PersonalizedRoadmap rm = engine.generateRoadmap(Map.of(), track);
            assertNotNull(rm);
            assertEquals(track, rm.getCareerTrack());
            assertFalse(rm.getAllMilestones().isEmpty(), "Must contain milestones for " + track);
            assertTrue(rm.getTotalEstimatedWeeks() > 0, "Must calculate total estimated weeks");
        }
    }
}
