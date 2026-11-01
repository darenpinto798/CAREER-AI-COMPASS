package com.careercompass.model;

import com.careercompass.data.CareerWeightsRepository;
import com.careercompass.data.QuizEngine;
import com.careercompass.data.QuizGenerator;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared application state container managing student profile, active quiz session,
 * and latest demonstrated quiz evaluation results.
 * Legacy subjective self-rating calculations and hardcoded readiness metrics have been removed.
 */
public class AppState {
    private static AppState instance;

    private Student currentStudent;
    private QuizEngine currentQuizEngine;
    private QuizResult latestQuizResult;
    private final QuizGenerator quizGenerator;
    private WeeklyProgressTracker weeklyProgressTracker;

    private AppState() {
        this.quizGenerator = new QuizGenerator();
        this.weeklyProgressTracker = new WeeklyProgressTracker();
        // Default student initialized with one of the 8 standardized career tracks
        this.currentStudent = new Student("Alex Morgan", "Undergraduate (B.S. Computer Science)", "Cybersecurity", "2026");
    }

    public static synchronized AppState getInstance() {
        if (instance == null) {
            instance = new AppState();
        }
        return instance;
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public void setCurrentStudent(Student currentStudent) {
        this.currentStudent = currentStudent;
    }

    public List<String> getAvailableCareerTracks() {
        return CareerWeightsRepository.getInstance().getAllCareerTracks();
    }

    /**
     * Initializes a new objective 20-question quiz session for the student's selected career.
     */
    public QuizEngine startNewQuiz(String careerTrack) {
        List<QuizQuestion> questions = quizGenerator.generateQuiz(careerTrack);
        this.currentQuizEngine = new QuizEngine(currentStudent.getName(), careerTrack, questions);
        return currentQuizEngine;
    }

    public QuizEngine getCurrentQuizEngine() {
        return currentQuizEngine;
    }

    public void setCurrentQuizEngine(QuizEngine currentQuizEngine) {
        this.currentQuizEngine = currentQuizEngine;
    }

    public QuizResult getLatestQuizResult() {
        return latestQuizResult;
    }

    public void setLatestQuizResult(QuizResult latestQuizResult) {
        this.latestQuizResult = latestQuizResult;
        this.latestRoadmap = null;
    }

    public WeeklyProgressTracker getWeeklyProgressTracker() {
        if (weeklyProgressTracker == null) {
            weeklyProgressTracker = new WeeklyProgressTracker();
        }
        return weeklyProgressTracker;
    }

    public void setWeeklyProgressTracker(WeeklyProgressTracker weeklyProgressTracker) {
        this.weeklyProgressTracker = weeklyProgressTracker;
    }

    public void reset() {
        this.currentStudent = new Student("Alex Morgan", "Undergraduate (B.S. Computer Science)", "Cybersecurity", "2026");
        this.currentQuizEngine = null;
        this.latestQuizResult = null;
        this.latestRoadmap = null;
        if (this.weeklyProgressTracker != null) {
            this.weeklyProgressTracker.reset();
        }
    }

    /**
     * Returns objective demonstrated readiness score from the latest quiz result (0-100%).
     */
    public int getReadinessScore() {
        if (latestQuizResult != null) {
            return (int) Math.round(latestQuizResult.getOverallScore());
        }
        return 0;
    }

    /**
     * Convenience method to retrieve current demonstrated skills from latest quiz result.
     */
    public List<Skill> getDemonstratedSkills() {
        List<Skill> skills = new ArrayList<>();
        if (latestQuizResult != null && latestQuizResult.getSkillProfile() != null) {
            for (SkillResult sr : latestQuizResult.getSkillProfile().getSkillResults()) {
                // Map percentage to a 1-5 scale for visual representations
                int level = Math.max(1, (int) Math.round((sr.getScorePercentage() / 100.0) * 5.0));
                skills.add(new Skill(sr.getSkill(), latestQuizResult.getSelectedCareerTrack(), level, 4, sr.getClassification()));
            }
        }
        return skills;
    }

    public List<Skill> getSkills() {
        return getDemonstratedSkills();
    }

    public void setSkills(List<Skill> skills) {
        // No-op for legacy compatibility; scoring is governed solely by objective quiz
    }

    private final com.careercompass.data.PersonalizedRoadmapEngine roadmapEngine = new com.careercompass.data.PersonalizedRoadmapEngine();
    private PersonalizedRoadmap latestRoadmap;

    public PersonalizedRoadmap generatePersonalizedRoadmap() {
        if (latestQuizResult != null) {
            this.latestRoadmap = roadmapEngine.generateRoadmap(
                    latestQuizResult.getSkillProfile(),
                    latestQuizResult.getSelectedCareerTrack()
            );
            return latestRoadmap;
        }
        return null;
    }

    public PersonalizedRoadmap getLatestRoadmap() {
        if (latestRoadmap == null && latestQuizResult != null) {
            generatePersonalizedRoadmap();
        }
        return latestRoadmap;
    }

    public List<RoadmapItem> getRoadmapItems() {
        List<RoadmapItem> items = new ArrayList<>();
        if (latestQuizResult != null && latestQuizResult.getSkillProfile() != null) {
            PersonalizedRoadmap rm = getLatestRoadmap();
            if (rm != null) {
                for (RoadmapMilestone rmNode : rm.getActiveLearningPath()) {
                    String type = "Foundation".equalsIgnoreCase(rmNode.getStage()) ? "Course" :
                            ("Intermediate".equalsIgnoreCase(rmNode.getStage()) ? "Project Idea" : "Certification");
                    items.add(new RoadmapItem(rmNode.getSkill() + ": " + rmNode.getMilestoneGoal(),
                            type,
                            "Stage: " + rmNode.getStage() + " • Topics: " + String.join(", ", rmNode.getRecommendedTopics()),
                            rmNode.getEstimatedWeeks() + " Weeks",
                            false));
                }
            }
        }
        if (items.isEmpty()) {
            items.add(new RoadmapItem("Industry Certification Accelerator", "Certification",
                    "Validate your strong demonstrated profile with formal credentials", "4 Weeks", false));
        }
        return items;
    }
}
