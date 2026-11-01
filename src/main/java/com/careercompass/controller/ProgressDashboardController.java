package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.RoadmapItem;
import com.careercompass.model.Skill;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.util.List;

/**
 * Controller for Progress Tracking Dashboard screen.
 * Displays overall readiness score, milestone statistics, JavaFX charts
 * (LineChart & BarChart with static sample data), and a "Re-assess Skills" navigation action.
 */
public class ProgressDashboardController {

    @FXML
    private Label studentHeaderLabel;

    @FXML
    private Label readinessScoreLabel;

    @FXML
    private Label milestonesDoneLabel;

    @FXML
    private Label targetGoalLabel;

    @FXML
    private LineChart<String, Number> readinessLineChart;

    @FXML
    private CategoryAxis lineXAxis;

    @FXML
    private NumberAxis lineYAxis;

    @FXML
    private BarChart<String, Number> domainBarChart;

    @FXML
    private CategoryAxis barXAxis;

    @FXML
    private NumberAxis barYAxis;

    @FXML
    public void initialize() {
        String studentName = AppState.getInstance().getCurrentStudent().getName();
        String career = AppState.getInstance().getCurrentStudent().getTargetCareer();
        int score = AppState.getInstance().getReadinessScore();

        studentHeaderLabel.setText("Performance Analytics for " + studentName + " (" + career + ")");
        readinessScoreLabel.setText(score + "%");

        List<RoadmapItem> items = AppState.getInstance().getRoadmapItems();
        long completed = items.stream().filter(RoadmapItem::isCompleted).count();
        milestonesDoneLabel.setText(completed + " / " + items.size() + " Done");

        targetGoalLabel.setText("85% Target (Q4 2026)");

        populateLineChart();
        populateBarChart();
    }

    /**
     * Populates LineChart showing historical readiness trend and future projection with sample data.
     */
    private void populateLineChart() {
        readinessLineChart.getData().clear();
        lineYAxis.setAutoRanging(false);
        lineYAxis.setLowerBound(30);
        lineYAxis.setUpperBound(100);
        lineYAxis.setTickUnit(10);

        XYChart.Series<String, Number> actualSeries = new XYChart.Series<>();
        actualSeries.setName("Historical Progress");
        actualSeries.getData().add(new XYChart.Data<>("Month 1", 42));
        actualSeries.getData().add(new XYChart.Data<>("Month 2", 50));
        actualSeries.getData().add(new XYChart.Data<>("Month 3", 58));
        actualSeries.getData().add(new XYChart.Data<>("Current", AppState.getInstance().getReadinessScore()));

        XYChart.Series<String, Number> projectedSeries = new XYChart.Series<>();
        projectedSeries.setName("Projected Path (Post-Roadmap)");
        projectedSeries.getData().add(new XYChart.Data<>("Current", AppState.getInstance().getReadinessScore()));
        projectedSeries.getData().add(new XYChart.Data<>("Month 5", 78));
        projectedSeries.getData().add(new XYChart.Data<>("Month 6", 88));

        readinessLineChart.getData().addAll(actualSeries, projectedSeries);
    }

    /**
     * Populates BarChart showing assessed level vs required benchmark across skills.
     */
    private void populateBarChart() {
        domainBarChart.getData().clear();
        barYAxis.setAutoRanging(false);
        barYAxis.setLowerBound(0);
        barYAxis.setUpperBound(5);
        barYAxis.setTickUnit(1);

        XYChart.Series<String, Number> yourScoreSeries = new XYChart.Series<>();
        yourScoreSeries.setName("Your Level");

        XYChart.Series<String, Number> benchmarkSeries = new XYChart.Series<>();
        benchmarkSeries.setName("Required Benchmark");

        List<Skill> skills = AppState.getInstance().getSkills();
        // Take up to first 5-6 skills for clean chart presentation
        int limit = Math.min(skills.size(), 6);
        for (int i = 0; i < limit; i++) {
            Skill s = skills.get(i);
            // Shorten name if needed for chart label
            String shortName = s.getName().length() > 14 ? s.getName().substring(0, 12) + ".." : s.getName();
            yourScoreSeries.getData().add(new XYChart.Data<>(shortName, s.getCurrentLevel()));
            benchmarkSeries.getData().add(new XYChart.Data<>(shortName, s.getRequiredLevel()));
        }

        domainBarChart.getData().addAll(yourScoreSeries, benchmarkSeries);
    }

    @FXML
    private void handleReassessSkills() {
        // Navigates back to Screen 2: Skill Assessment as requested
        SceneManager.showSkillAssessmentScreen();
    }

    @FXML
    private void handleBackToRoadmap() {
        SceneManager.showRoadmapScreen();
    }

    @FXML
    private void handleRestartProfile() {
        SceneManager.showProfileScreen();
    }
}
