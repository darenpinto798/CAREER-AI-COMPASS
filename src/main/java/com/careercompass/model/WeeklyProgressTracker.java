package com.careercompass.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks student's weekly roadmap progress, assessment scores, and due dates.
 */
public class WeeklyProgressTracker {

    private LocalDate enrollmentDate;
    private final Map<String, WeeklyAssessmentResult> resultsByKey = new LinkedHashMap<>();

    public WeeklyProgressTracker() {
        this.enrollmentDate = LocalDate.now();
    }

    public WeeklyProgressTracker(LocalDate enrollmentDate) {
        this.enrollmentDate = (enrollmentDate != null) ? enrollmentDate : LocalDate.now();
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = (enrollmentDate != null) ? enrollmentDate : LocalDate.now();
    }

    public static String buildKey(String careerTrack, String skill, int weekNumber) {
        String c = (careerTrack != null) ? careerTrack.trim().toLowerCase() : "";
        String s = (skill != null) ? skill.trim().toLowerCase() : "";
        return c + "::" + s + "::w" + weekNumber;
    }

    public void recordResult(WeeklyAssessmentResult result) {
        if (result != null) {
            String key = buildKey(result.getCareerTrack(), result.getSkill(), result.getWeekNumber());
            resultsByKey.put(key, result);
        }
    }

    public WeeklyAssessmentResult getResult(String careerTrack, String skill, int weekNumber) {
        String key = buildKey(careerTrack, skill, weekNumber);
        return resultsByKey.get(key);
    }

    public boolean isWeekPassed(String careerTrack, String skill, int weekNumber) {
        WeeklyAssessmentResult res = getResult(careerTrack, skill, weekNumber);
        return res != null && res.isPassed();
    }

    /**
     * Calculates the due date for a given sequential week index.
     * Week 1 is due at enrollmentDate + 7 days; Week 2 at + 14 days, etc.
     */
    public LocalDate getDueDate(int overallWeekNumber) {
        int days = Math.max(1, overallWeekNumber) * 7;
        return enrollmentDate.plusDays(days);
    }

    /**
     * Returns true if today has reached or passed the due date and the assessment is not yet passed.
     */
    public boolean isWeekOverdue(int overallWeekNumber, String careerTrack, String skill, int weekNumber) {
        if (isWeekPassed(careerTrack, skill, weekNumber)) {
            return false;
        }
        LocalDate due = getDueDate(overallWeekNumber);
        return !LocalDate.now().isBefore(due);
    }

    public Map<String, WeeklyAssessmentResult> getAllResults() {
        return Collections.unmodifiableMap(resultsByKey);
    }

    public void reset() {
        this.resultsByKey.clear();
        this.enrollmentDate = LocalDate.now();
    }
}
