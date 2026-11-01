package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Legacy ReadinessController retained for backwards compatibility.
 * Sourced directly from verified objective quiz readiness score.
 */
public class ReadinessController {

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusTierLabel;

    @FXML
    private Label candidateNameLabel;

    @FXML
    private Label summaryTextLabel;

    @FXML
    public void initialize() {
        int score = AppState.getInstance().getReadinessScore();
        String studentName = AppState.getInstance().getCurrentStudent() != null
                ? AppState.getInstance().getCurrentStudent().getName() : "Candidate";
        String career = AppState.getInstance().getCurrentStudent() != null
                ? AppState.getInstance().getCurrentStudent().getTargetCareer() : "Cybersecurity";

        if (scoreLabel != null) {
            scoreLabel.setText(score + "%");
        }
        if (candidateNameLabel != null) {
            candidateNameLabel.setText(studentName + " • " + career);
        }

        if (statusTierLabel != null) {
            if (score >= 80) {
                statusTierLabel.setText("High Market Match • Job Ready");
                statusTierLabel.setStyle("-fx-text-fill: #2E7D32; -fx-background-color: #E8F5E9;");
            } else if (score >= 60) {
                statusTierLabel.setText("Moderate Market Match • Developing");
                statusTierLabel.setStyle("-fx-text-fill: #E65100; -fx-background-color: #FFF3E0;");
            } else {
                statusTierLabel.setText("Foundational Level • Skill Acquisition Needed");
                statusTierLabel.setStyle("-fx-text-fill: #C62828; -fx-background-color: #FFEBEE;");
            }
        }

        if (summaryTextLabel != null) {
            summaryTextLabel.setText(
                    "Demonstrated score: " + score + "% for " + career + " track based on verified objective assessment."
            );
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.showQuizResultsScreen();
    }

    @FXML
    private void handleViewRoadmap() {
        SceneManager.showCareerFitScreen();
    }
}