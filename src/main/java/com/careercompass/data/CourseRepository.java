package com.careercompass.data;

import com.careercompass.model.CourseRecommendation;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Repository loading and validating courses.csv strictly from application resources.
 */
public class CourseRepository {

    private static CourseRepository instance;

    private final List<CourseRecommendation> allCourses = new ArrayList<>();
    private final Map<String, Map<String, List<CourseRecommendation>>> coursesByTrackAndSkill = new LinkedHashMap<>();
    private final Set<String> courseIds = new HashSet<>();

    private CourseRepository() {
        loadCourses("/data/courses.csv");
    }

    public static synchronized CourseRepository getInstance() {
        if (instance == null) {
            instance = new CourseRepository();
        }
        return instance;
    }

    public synchronized void reload(String resourcePath) {
        loadCourses(resourcePath);
    }

    private void loadCourses(String resourcePath) {
        allCourses.clear();
        coursesByTrackAndSkill.clear();
        courseIds.clear();

        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Courses CSV not found at classpath resource: " + resourcePath);
        }

        List<String> validTracks = CareerWeightsRepository.getInstance().getAllCareerTracks();
        Set<String> validTrackSet = new HashSet<>(validTracks);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalStateException("Courses CSV is empty: " + resourcePath);
            }

            List<String> headers = CsvParser.parseLine(headerLine);
            validateHeaders(headers, resourcePath);

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                List<String> tokens = CsvParser.parseLine(line);
                if (tokens.size() < 8) {
                    throw new IllegalStateException(String.format(
                            "Malformed row at line %d in %s. Expected 8 columns, got %d: %s",
                            lineNum, resourcePath, tokens.size(), line));
                }

                String id = tokens.get(0).trim();
                String name = tokens.get(1).trim();
                String provider = tokens.get(2).trim();
                String career = tokens.get(3).trim();
                String skill = tokens.get(4).trim();
                String level = tokens.get(5).trim();
                String description = tokens.get(6).trim();
                String url = tokens.get(7).trim();

                // Validation: duplicate ID
                if (!courseIds.add(id)) {
                    throw new IllegalStateException("Duplicate course_id detected at line " + lineNum + ": " + id);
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

                // Validation: URL required
                if (url.isEmpty() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
                    throw new IllegalStateException("Missing or invalid official_url at line " + lineNum + ": '" + url + "'");
                }

                CourseRecommendation course = new CourseRecommendation(
                        id, name, provider, career, skill, level, description, url
                );

                allCourses.add(course);
                coursesByTrackAndSkill
                        .computeIfAbsent(career, k -> new LinkedHashMap<>())
                        .computeIfAbsent(skill, k -> new ArrayList<>())
                        .add(course);
            }

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load courses from " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    private void validateHeaders(List<String> headers, String resourcePath) {
        List<String> expected = List.of(
                "course_id", "course_name", "provider", "career_track", "skill", "level", "description", "official_url"
        );
        for (int i = 0; i < expected.size(); i++) {
            if (i >= headers.size() || !headers.get(i).equalsIgnoreCase(expected.get(i))) {
                throw new IllegalStateException("Invalid header in " + resourcePath + ". Expected " + expected + ", got " + headers);
            }
        }
    }

    public List<CourseRecommendation> getCoursesForSkill(String careerTrack, String skill) {
        Map<String, List<CourseRecommendation>> skillMap = coursesByTrackAndSkill.get(careerTrack);
        if (skillMap != null && skillMap.containsKey(skill)) {
            return Collections.unmodifiableList(skillMap.get(skill));
        }
        return Collections.emptyList();
    }

    public List<CourseRecommendation> getAllCourses() {
        return Collections.unmodifiableList(allCourses);
    }
}
