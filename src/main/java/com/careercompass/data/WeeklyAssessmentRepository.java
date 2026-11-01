package com.careercompass.data;

import com.careercompass.model.WeeklyAssessment;
import com.careercompass.model.WeeklyAssessmentQuestion;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository loading and validating weekly_assessment_questions.csv strictly from application resources.
 * Validates headers, valid career tracks, valid skills, valid correct_option values,
 * duplicate IDs, and malformed rows.
 */
public class WeeklyAssessmentRepository {

    private static WeeklyAssessmentRepository instance;

    // Map: careerTrack -> skill -> week -> list of questions
    private final Map<String, Map<String, Map<Integer, List<WeeklyAssessmentQuestion>>>> questionsByWeek = new LinkedHashMap<>();
    // Flattened by careerTrack -> skill -> list of all questions
    private final Map<String, Map<String, List<WeeklyAssessmentQuestion>>> questionsBySkill = new LinkedHashMap<>();
    private final Set<String> allAssessmentIds = new HashSet<>();

    private WeeklyAssessmentRepository() {
        loadQuestions("/data/weekly_assessment_questions.csv");
    }

    public static synchronized WeeklyAssessmentRepository getInstance() {
        if (instance == null) {
            instance = new WeeklyAssessmentRepository();
        }
        return instance;
    }

    public synchronized void reload(String resourcePath) {
        loadQuestions(resourcePath);
    }

    private void loadQuestions(String resourcePath) {
        questionsByWeek.clear();
        questionsBySkill.clear();
        allAssessmentIds.clear();

        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Weekly assessment questions CSV not found at classpath resource: " + resourcePath);
        }

        List<String> validTracks = CareerWeightsRepository.getInstance().getAllCareerTracks();
        Set<String> validTrackSet = new HashSet<>(validTracks);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Weekly assessment CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            validateHeaders(headers, resourcePath);

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 13) {
                    throw new IllegalStateException(String.format(
                            "Malformed row at line %d in %s. Expected 13 columns, got %d: %s",
                            lineNum, resourcePath, tokens.size(), line));
                }

                String id = tokens.get(0).trim();
                String career = tokens.get(1).trim();
                String skill = tokens.get(2).trim();
                String stage = tokens.get(3).trim();
                int month;
                try {
                    month = Integer.parseInt(tokens.get(4).trim());
                    if (month < 1) throw new NumberFormatException("month must be >= 1");
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid month at line " + lineNum + ": " + tokens.get(4));
                }

                int week;
                try {
                    week = Integer.parseInt(tokens.get(5).trim());
                    if (week < 1) throw new NumberFormatException("week must be >= 1");
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid week at line " + lineNum + ": " + tokens.get(5));
                }

                String question = tokens.get(6).trim();
                String optA = tokens.get(7).trim();
                String optB = tokens.get(8).trim();
                String optC = tokens.get(9).trim();
                String optD = tokens.get(10).trim();
                String corr = tokens.get(11).trim().toUpperCase();
                String explanation = tokens.get(12).trim();

                // Validation: duplicate ID
                if (!allAssessmentIds.add(id)) {
                    throw new IllegalStateException("Duplicate assessment_id detected at line " + lineNum + ": " + id);
                }

                // Validation: career track
                if (!validTrackSet.contains(career)) {
                    throw new IllegalStateException("Invalid career_track at line " + lineNum + ": '" + career + "'");
                }

                // Validation: valid skill
                List<String> skillsForTrack = CareerWeightsRepository.getInstance().getSkillsForCareer(career);
                if (!skillsForTrack.contains(skill)) {
                    throw new IllegalStateException("Invalid skill '" + skill + "' for career '" + career + "' at line " + lineNum);
                }

                // Validation: correct option
                if (!List.of("A", "B", "C", "D").contains(corr)) {
                    throw new IllegalStateException("Invalid correct_option '" + corr + "' at line " + lineNum + ". Must be A, B, C, or D.");
                }

                if (question.isEmpty() || optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
                    throw new IllegalStateException("Empty question or option detected at line " + lineNum);
                }

                WeeklyAssessmentQuestion q = new WeeklyAssessmentQuestion(
                        id, career, skill, stage, month, week, question, optA, optB, optC, optD, corr, explanation
                );

                questionsByWeek
                        .computeIfAbsent(career, k -> new LinkedHashMap<>())
                        .computeIfAbsent(skill, k -> new LinkedHashMap<>())
                        .computeIfAbsent(week, k -> new ArrayList<>())
                        .add(q);

                questionsBySkill
                        .computeIfAbsent(career, k -> new LinkedHashMap<>())
                        .computeIfAbsent(skill, k -> new ArrayList<>())
                        .add(q);
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load weekly assessment questions from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    private void validateHeaders(List<String> headers, String resourcePath) {
        List<String> expected = List.of(
                "assessment_id", "career_track", "skill", "roadmap_stage", "month", "week",
                "question", "option_a", "option_b", "option_c", "option_d",
                "correct_option", "explanation"
        );
        for (int i = 0; i < expected.size(); i++) {
            if (i >= headers.size() || !headers.get(i).equalsIgnoreCase(expected.get(i))) {
                throw new IllegalStateException("Invalid header in " + resourcePath + ". Expected " + expected + ", got " + headers);
            }
        }
    }

    /**
     * Generates a 5-question weekly assessment for the given career track, skill, and week.
     * Question order is randomized.
     * Answer option order for each question is randomized while preserving mathematical correctness.
     */
    public WeeklyAssessment generateAssessment(String careerTrack, String skill, int weekNumber) {
        List<WeeklyAssessmentQuestion> pool = new ArrayList<>();

        Map<String, Map<Integer, List<WeeklyAssessmentQuestion>>> skillMap = questionsByWeek.get(careerTrack);
        if (skillMap != null && skillMap.containsKey(skill)) {
            Map<Integer, List<WeeklyAssessmentQuestion>> weekMap = skillMap.get(skill);
            if (weekMap != null && weekMap.containsKey(weekNumber)) {
                pool.addAll(weekMap.get(weekNumber));
            }
        }

        // If fewer than 5 match the specific week, supplement from the same skill
        if (pool.size() < 5) {
            Map<String, List<WeeklyAssessmentQuestion>> trackSkills = questionsBySkill.get(careerTrack);
            if (trackSkills != null && trackSkills.containsKey(skill)) {
                for (WeeklyAssessmentQuestion q : trackSkills.get(skill)) {
                    if (!pool.contains(q)) {
                        pool.add(q);
                    }
                    if (pool.size() >= 10) break;
                }
            }
        }

        if (pool.isEmpty()) {
            throw new IllegalArgumentException("No assessment questions available for career: " + careerTrack + ", skill: " + skill);
        }

        // Randomize question selection and pick exactly 5
        Collections.shuffle(pool);
        int takeCount = Math.min(5, pool.size());
        List<WeeklyAssessmentQuestion> selected = new ArrayList<>(pool.subList(0, takeCount));

        // Randomize answer option order while preserving correctness
        List<WeeklyAssessmentQuestion> randomizedQuestions = new ArrayList<>();
        for (WeeklyAssessmentQuestion q : selected) {
            randomizedQuestions.add(q.withRandomizedOptions());
        }

        return new WeeklyAssessment(careerTrack, skill, weekNumber, randomizedQuestions);
    }

    public int getTotalQuestionsCount() {
        return allAssessmentIds.size();
    }
}
