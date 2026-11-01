package com.careercompass.data;

import com.careercompass.model.RoadmapMilestone;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository loading and validating roadmap_blueprint.csv strictly from application resources.
 */
public class RoadmapBlueprintRepository {
    private static RoadmapBlueprintRepository instance;

    private final Map<String, List<RoadmapMilestone>> blueprintByCareer = new LinkedHashMap<>();

    private RoadmapBlueprintRepository() {
        loadBlueprint("/data/roadmap_blueprint.csv");
    }

    public static synchronized RoadmapBlueprintRepository getInstance() {
        if (instance == null) {
            instance = new RoadmapBlueprintRepository();
        }
        return instance;
    }

    private void loadBlueprint(String resourcePath) {
        blueprintByCareer.clear();

        // Strictly load from classpath resource, not machine file path
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Roadmap blueprint CSV not found at classpath resource path: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Roadmap blueprint CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            validateHeaders(headers);

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 9) {
                    throw new IllegalStateException(String.format("Malformed row at line %d in %s. Expected 9 columns, got %d: %s",
                            lineNum, resourcePath, tokens.size(), line));
                }

                String career = tokens.get(0).trim();
                String skill = tokens.get(1).trim();
                String stage = tokens.get(2).trim();
                String prereqStr = tokens.get(3).trim();
                double targetScore;
                try {
                    targetScore = Double.parseDouble(tokens.get(4).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid target_score at line " + lineNum + ": " + tokens.get(4));
                }

                String basePriority = tokens.get(5).trim();
                int estimatedWeeks;
                try {
                    estimatedWeeks = Integer.parseInt(tokens.get(6).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid estimated_weeks at line " + lineNum + ": " + tokens.get(6));
                }

                String topicsStr = tokens.get(7).trim();
                String milestone = tokens.get(8).trim();

                List<String> prerequisites = new ArrayList<>();
                if (!prereqStr.isEmpty()) {
                    for (String p : prereqStr.split(";")) {
                        if (!p.trim().isEmpty()) {
                            prerequisites.add(p.trim());
                        }
                    }
                }

                List<String> topics = new ArrayList<>();
                if (!topicsStr.isEmpty()) {
                    for (String t : topicsStr.split(";")) {
                        if (!t.trim().isEmpty()) {
                            topics.add(t.trim());
                        }
                    }
                }

                RoadmapMilestone rm = new RoadmapMilestone(career, skill, stage, prerequisites,
                        targetScore, basePriority, estimatedWeeks, topics, milestone);

                blueprintByCareer.computeIfAbsent(career, k -> new ArrayList<>()).add(rm);
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load roadmap blueprint from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    private void validateHeaders(List<String> headers) {
        List<String> expected = List.of(
                "career_track", "skill", "stage", "prerequisites", "target_score",
                "base_priority", "estimated_weeks", "recommended_topics", "milestone"
        );
        for (int i = 0; i < expected.size(); i++) {
            if (i >= headers.size() || !headers.get(i).equalsIgnoreCase(expected.get(i))) {
                throw new IllegalStateException("Invalid header in roadmap_blueprint.csv. Expected " + expected + ", got " + headers);
            }
        }
    }

    public List<RoadmapMilestone> getBlueprintForCareer(String careerTrack) {
        List<RoadmapMilestone> list = blueprintByCareer.get(careerTrack);
        if (list == null) {
            throw new IllegalArgumentException("No roadmap blueprint found for career: " + careerTrack);
        }
        return Collections.unmodifiableList(list);
    }

    public Set<String> getCareerTracks() {
        return Collections.unmodifiableSet(blueprintByCareer.keySet());
    }

    public int getTotalMilestones() {
        return blueprintByCareer.values().stream().mapToInt(List::size).sum();
    }
}
