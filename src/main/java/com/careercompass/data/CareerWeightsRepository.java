package com.careercompass.data;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository for loading and validating career_skill_weights.csv.
 * Source of truth for career track definitions and their skill weights.
 */
public class CareerWeightsRepository {
    private static CareerWeightsRepository instance;

    private final Map<String, Map<String, Double>> weightsByCareer = new LinkedHashMap<>();

    private CareerWeightsRepository() {
        loadWeights("/data/career_skill_weights.csv");
    }

    public static synchronized CareerWeightsRepository getInstance() {
        if (instance == null) {
            instance = new CareerWeightsRepository();
        }
        return instance;
    }

    private void loadWeights(String resourcePath) {
        weightsByCareer.clear();

        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Career skill weights CSV not found at resource path: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Career skill weights CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            if (headers.size() < 3 ||
                    !headers.get(0).equalsIgnoreCase("career_track") ||
                    !headers.get(1).equalsIgnoreCase("skill") ||
                    !headers.get(2).equalsIgnoreCase("weight")) {
                throw new IllegalStateException("Invalid header in career_skill_weights.csv. Expected career_track,skill,weight");
            }

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 3) {
                    throw new IllegalStateException("Malformed weight row at line " + lineNum + ": " + line);
                }

                String career = tokens.get(0).trim();
                String skill = tokens.get(1).trim();
                double weight;
                try {
                    weight = Double.parseDouble(tokens.get(2).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("Invalid weight number at line " + lineNum + ": " + tokens.get(2));
                }

                if (weight <= 0.0 || weight > 1.0) {
                    throw new IllegalStateException("Weight out of bounds (0, 1] at line " + lineNum + ": " + weight);
                }

                weightsByCareer.computeIfAbsent(career, k -> new LinkedHashMap<>()).put(skill, weight);
            }

            // Validate that the sum of weights for each career is approximately 1.0 (tolerance 0.02)
            for (Map.Entry<String, Map<String, Double>> entry : weightsByCareer.entrySet()) {
                double sum = entry.getValue().values().stream().mapToDouble(Double::doubleValue).sum();
                if (Math.abs(sum - 1.0) > 0.02) {
                    throw new IllegalStateException(String.format(
                            "Invalid weights for '%s': weights sum to %.4f, expected 1.00",
                            entry.getKey(), sum));
                }
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load career weights from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    public Map<String, Double> getWeightsForCareer(String careerTrack) {
        Map<String, Double> w = weightsByCareer.get(careerTrack);
        if (w == null) {
            throw new IllegalArgumentException("No skill weights configured for career track: " + careerTrack);
        }
        return Collections.unmodifiableMap(w);
    }

    public List<String> getSkillsForCareer(String careerTrack) {
        Map<String, Double> w = weightsByCareer.get(careerTrack);
        if (w == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(w.keySet());
    }

    public List<String> getAllCareerTracks() {
        return new ArrayList<>(weightsByCareer.keySet());
    }

    public Map<String, Map<String, Double>> getAllWeights() {
        return Collections.unmodifiableMap(weightsByCareer);
    }
}
