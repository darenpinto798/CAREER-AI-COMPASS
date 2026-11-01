package com.careercompass.data;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository for loading and validating quiz_blueprint.csv.
 * Enforces the balanced 20-question skill quota for each career track.
 */
public class QuizBlueprintRepository {
    private static QuizBlueprintRepository instance;

    private final Map<String, Map<String, Integer>> blueprintsByCareer = new LinkedHashMap<>();

    private QuizBlueprintRepository() {
        loadBlueprints("/data/quiz_blueprint.csv");
    }

    public static synchronized QuizBlueprintRepository getInstance() {
        if (instance == null) {
            instance = new QuizBlueprintRepository();
        }
        return instance;
    }

    private void loadBlueprints(String resourcePath) {
        blueprintsByCareer.clear();

        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Quiz blueprint CSV not found at resource path: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Quiz blueprint CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            if (headers.size() < 3 ||
                    !headers.get(0).equalsIgnoreCase("career_track") ||
                    !headers.get(1).equalsIgnoreCase("skill") ||
                    !headers.get(2).equalsIgnoreCase("question_count")) {
                throw new IllegalStateException("Invalid header in quiz_blueprint.csv. Expected career_track,skill,question_count");
            }

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 3) {
                    throw new IllegalStateException("Malformed blueprint row at line " + lineNum + ": " + line);
                }

                String career = tokens.get(0).trim();
                String skill = tokens.get(1).trim();
                int count;
                try {
                    count = Integer.parseInt(tokens.get(2).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid question count at line " + lineNum + ": " + tokens.get(2));
                }

                if (count <= 0) {
                    throw new IllegalStateException("Question count must be positive at line " + lineNum + ": " + count);
                }

                blueprintsByCareer.computeIfAbsent(career, k -> new LinkedHashMap<>()).put(skill, count);
            }

            // Validate that every career track sums to exactly 20 questions
            for (Map.Entry<String, Map<String, Integer>> entry : blueprintsByCareer.entrySet()) {
                int total = entry.getValue().values().stream().mapToInt(Integer::intValue).sum();
                if (total != 20) {
                    throw new IllegalStateException(String.format(
                            "Invalid blueprint for '%s': total question quota is %d, expected exactly 20",
                            entry.getKey(), total));
                }
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load quiz blueprint from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    public Map<String, Integer> getBlueprintForCareer(String careerTrack) {
        Map<String, Integer> bp = blueprintsByCareer.get(careerTrack);
        if (bp == null) {
            throw new IllegalArgumentException("No blueprint configured for career track: " + careerTrack);
        }
        return Collections.unmodifiableMap(bp);
    }

    public Set<String> getCareerTracks() {
        return Collections.unmodifiableSet(blueprintsByCareer.keySet());
    }
}
