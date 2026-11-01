package com.careercompass.data;

import com.careercompass.model.CertificationRecommendation;
import com.careercompass.model.CourseRecommendation;
import com.careercompass.model.PersonalizedRoadmap;
import com.careercompass.model.RoadmapMilestone;

import java.util.*;

/**
 * Service providing skill-aligned course and certification recommendations.
 * Uses:
 * - student's selected/target career
 * - demonstrated skill scores from the objective assessment
 * - roadmap skill currently being learned
 * - skill classification / gap
 */
public class RecommendationService {

    private final CourseRepository courseRepository;
    private final CertificationRepository certificationRepository;

    public RecommendationService() {
        this(CourseRepository.getInstance(), CertificationRepository.getInstance());
    }

    public RecommendationService(CourseRepository courseRepository, CertificationRepository certificationRepository) {
        this.courseRepository = courseRepository;
        this.certificationRepository = certificationRepository;
    }

    /**
     * Returns skill-aligned course recommendations prioritized by:
     * 1. Currently active roadmap learning skill
     * 2. Unmastered skills with largest deficit gaps
     * 3. Course difficulty level matched to student's demonstrated score/classification
     */
    public List<CourseRecommendation> getRecommendedCourses(String targetCareer,
                                                            Map<String, Double> skillScores,
                                                            String currentLearningSkill,
                                                            PersonalizedRoadmap roadmap) {
        if (targetCareer == null) return Collections.emptyList();

        List<CourseRecommendation> allForTrack = new ArrayList<>();
        List<String> trackSkills = CareerWeightsRepository.getInstance().getSkillsForCareer(targetCareer);

        for (String skill : trackSkills) {
            allForTrack.addAll(courseRepository.getCoursesForSkill(targetCareer, skill));
        }

        Map<String, Double> scores = (skillScores != null) ? skillScores : Collections.emptyMap();
        String activeSkill = (currentLearningSkill != null) ? currentLearningSkill : "";

        // Calculate skill deficits if roadmap available
        Map<String, Double> deficits = new HashMap<>();
        if (roadmap != null) {
            for (RoadmapMilestone m : roadmap.getAllMilestones()) {
                deficits.put(m.getSkill(), m.getScoreGap());
            }
        }

        allForTrack.sort((c1, c2) -> {
            // Priority 1: Current active learning skill
            boolean c1Active = c1.getSkill().equalsIgnoreCase(activeSkill);
            boolean c2Active = c2.getSkill().equalsIgnoreCase(activeSkill);
            if (c1Active != c2Active) {
                return c1Active ? -1 : 1;
            }

            // Priority 2: Skill gap magnitude (largest deficit first)
            double d1 = deficits.getOrDefault(c1.getSkill(), 100.0 - scores.getOrDefault(c1.getSkill(), 0.0));
            double d2 = deficits.getOrDefault(c2.getSkill(), 100.0 - scores.getOrDefault(c2.getSkill(), 0.0));
            if (Double.compare(d2, d1) != 0) {
                return Double.compare(d2, d1); // higher deficit first
            }

            // Priority 3: Level appropriateness based on demonstrated score
            double s1 = scores.getOrDefault(c1.getSkill(), 0.0);
            int levelRank1 = computeLevelAffinity(c1.getLevel(), s1);
            int levelRank2 = computeLevelAffinity(c2.getLevel(), s1);
            return Integer.compare(levelRank1, levelRank2);
        });

        return allForTrack;
    }

    /**
     * Returns skill-aligned certification recommendations prioritized by:
     * 1. Currently active roadmap learning skill
     * 2. Career track alignment
     * 3. Certification level matched to student's demonstrated readiness
     */
    public List<CertificationRecommendation> getRecommendedCertifications(String targetCareer,
                                                                          Map<String, Double> skillScores,
                                                                          String currentLearningSkill,
                                                                          PersonalizedRoadmap roadmap) {
        if (targetCareer == null) return Collections.emptyList();

        List<CertificationRecommendation> allForTrack = new ArrayList<>();
        List<String> trackSkills = CareerWeightsRepository.getInstance().getSkillsForCareer(targetCareer);

        for (String skill : trackSkills) {
            allForTrack.addAll(certificationRepository.getCertificationsForSkill(targetCareer, skill));
        }

        Map<String, Double> scores = (skillScores != null) ? skillScores : Collections.emptyMap();
        String activeSkill = (currentLearningSkill != null) ? currentLearningSkill : "";

        Map<String, Double> deficits = new HashMap<>();
        if (roadmap != null) {
            for (RoadmapMilestone m : roadmap.getAllMilestones()) {
                deficits.put(m.getSkill(), m.getScoreGap());
            }
        }

        allForTrack.sort((c1, c2) -> {
            // Priority 1: Current active learning skill
            boolean c1Active = c1.getSkill().equalsIgnoreCase(activeSkill);
            boolean c2Active = c2.getSkill().equalsIgnoreCase(activeSkill);
            if (c1Active != c2Active) {
                return c1Active ? -1 : 1;
            }

            // Priority 2: Largest deficit gap
            double d1 = deficits.getOrDefault(c1.getSkill(), 100.0 - scores.getOrDefault(c1.getSkill(), 0.0));
            double d2 = deficits.getOrDefault(c2.getSkill(), 100.0 - scores.getOrDefault(c2.getSkill(), 0.0));
            if (Double.compare(d2, d1) != 0) {
                return Double.compare(d2, d1);
            }

            // Priority 3: Level rank based on score
            double score = scores.getOrDefault(c1.getSkill(), 0.0);
            int rank1 = computeCertLevelAffinity(c1.getLevel(), score);
            int rank2 = computeCertLevelAffinity(c2.getLevel(), score);
            return Integer.compare(rank1, rank2);
        });

        return allForTrack;
    }

    private int computeLevelAffinity(String level, double demonstratedScore) {
        String lvl = (level != null) ? level.trim().toLowerCase() : "beginner";
        if (demonstratedScore < 50.0) {
            // Priority Gap: Beginner preferred (rank 0), Intermediate (rank 1), Advanced (rank 2)
            if (lvl.contains("begin") || lvl.contains("found")) return 0;
            if (lvl.contains("inter")) return 1;
            return 2;
        } else if (demonstratedScore < 80.0) {
            // Developing: Intermediate preferred (rank 0), Beginner (rank 1), Advanced (rank 2)
            if (lvl.contains("inter")) return 0;
            if (lvl.contains("begin") || lvl.contains("found")) return 1;
            return 2;
        } else {
            // Mastered: Advanced preferred (rank 0), Intermediate (rank 1), Beginner (rank 2)
            if (lvl.contains("adv")) return 0;
            if (lvl.contains("inter")) return 1;
            return 2;
        }
    }

    private int computeCertLevelAffinity(String level, double demonstratedScore) {
        String lvl = (level != null) ? level.trim().toLowerCase() : "entry";
        if (demonstratedScore < 60.0) {
            if (lvl.contains("entry")) return 0;
            if (lvl.contains("assoc")) return 1;
            return 2;
        } else if (demonstratedScore < 80.0) {
            if (lvl.contains("assoc")) return 0;
            if (lvl.contains("prof")) return 1;
            return 2;
        } else {
            if (lvl.contains("prof")) return 0;
            if (lvl.contains("assoc")) return 1;
            return 2;
        }
    }
}
