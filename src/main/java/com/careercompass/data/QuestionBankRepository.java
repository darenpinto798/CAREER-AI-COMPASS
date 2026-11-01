package com.careercompass.data;

import com.careercompass.model.Question;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository for loading and validating question_bank.csv.
 */
public class QuestionBankRepository {
    private static QuestionBankRepository instance;

    private final List<Question> allQuestions = new ArrayList<>();
    private final Map<String, List<Question>> questionsByCareer = new LinkedHashMap<>();
    private final Map<String, Map<String, List<Question>>> questionsByCareerAndSkill = new LinkedHashMap<>();
    private final Set<String> questionIds = new HashSet<>();

    private QuestionBankRepository() {
        loadQuestionBank("/data/question_bank.csv");
    }

    public static synchronized QuestionBankRepository getInstance() {
        if (instance == null) {
            instance = new QuestionBankRepository();
        }
        return instance;
    }

    private void loadQuestionBank(String resourcePath) {
        allQuestions.clear();
        questionsByCareer.clear();
        questionsByCareerAndSkill.clear();
        questionIds.clear();

        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Question bank CSV not found at resource path: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Question bank CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            validateHeaders(headers);

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 11) {
                    throw new IllegalStateException(String.format("Malformed row at line %d in %s. Expected 11 columns, got %d: %s",
                            lineNum, resourcePath, tokens.size(), line));
                }

                String id = tokens.get(0).trim();
                String career = tokens.get(1).trim();
                String skill = tokens.get(2).trim();
                String difficulty = tokens.get(3).trim();
                String questionText = tokens.get(4).trim();
                String optionA = tokens.get(5).trim();
                String optionB = tokens.get(6).trim();
                String optionC = tokens.get(7).trim();
                String optionD = tokens.get(8).trim();
                String correctOption = tokens.get(9).trim().toUpperCase();
                String explanation = tokens.get(10).trim();

                if (id.isEmpty()) {
                    throw new IllegalStateException("Empty question_id at line " + lineNum);
                }
                if (questionIds.contains(id)) {
                    throw new IllegalStateException("Duplicate question_id found: " + id + " at line " + lineNum);
                }
                if (!List.of("A", "B", "C", "D").contains(correctOption)) {
                    throw new IllegalStateException("Invalid correct_option '" + correctOption + "' for question " + id);
                }

                Question question = new Question(id, career, skill, difficulty, questionText,
                        optionA, optionB, optionC, optionD, correctOption, explanation);

                allQuestions.add(question);
                questionIds.add(id);

                questionsByCareer.computeIfAbsent(career, k -> new ArrayList<>()).add(question);
                questionsByCareerAndSkill.computeIfAbsent(career, k -> new LinkedHashMap<>())
                        .computeIfAbsent(skill, k -> new ArrayList<>()).add(question);
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load question bank from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    private void validateHeaders(List<String> headers) {
        List<String> expected = List.of(
                "question_id", "career_track", "skill", "difficulty", "question",
                "option_a", "option_b", "option_c", "option_d", "correct_option", "explanation"
        );
        for (int i = 0; i < expected.size(); i++) {
            if (i >= headers.size() || !headers.get(i).equalsIgnoreCase(expected.get(i))) {
                throw new IllegalStateException("Invalid CSV header in question_bank.csv. Expected " + expected + ", but got " + headers);
            }
        }
    }

    public List<Question> getAllQuestions() {
        return Collections.unmodifiableList(allQuestions);
    }

    public List<Question> getQuestionsForCareer(String careerTrack) {
        List<Question> list = questionsByCareer.get(careerTrack);
        return list != null ? Collections.unmodifiableList(list) : Collections.emptyList();
    }

    public List<Question> getQuestionsForSkill(String careerTrack, String skill) {
        Map<String, List<Question>> skillMap = questionsByCareerAndSkill.get(careerTrack);
        if (skillMap != null) {
            List<Question> list = skillMap.get(skill);
            if (list != null) {
                return Collections.unmodifiableList(list);
            }
        }
        return Collections.emptyList();
    }

    public Set<String> getCareerTracks() {
        return Collections.unmodifiableSet(questionsByCareer.keySet());
    }

    public int getQuestionCount() {
        return allQuestions.size();
    }
}
