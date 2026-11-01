package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.QuizResult;
import com.careercompass.model.SkillResult;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controller for the Quiz Results & Demonstrated Skill Profile screen.
 * Displays overall performance, correct/total count, and skill-by-skill competency classifications.
 */
public class QuizResultsController {

    @FXML
    private Label selectedInterestLabel;

    @FXML
    private Label candidateSubtitleLabel;

    @FXML
    private Label overallScorePercentageLabel;

    @FXML
    private Label correctRatioLabel;

    @FXML
    private Label performanceTierBadge;

    @FXML
    private VBox skillsBreakdownContainer;

    @FXML
    private Label alignmentSummaryLabel;

    @FXML
    public void initialize() {
        QuizResult result = AppState.getInstance().getLatestQuizResult();
        if (result == null) {
            // Fallback for safety if opened directly
            SceneManager.showProfileScreen();
            return;
        }

        selectedInterestLabel.setText(result.getSelectedCareerTrack());
        candidateSubtitleLabel.setText("Candidate: " + result.getCandidateName() + " • Objective Assessment Results");

        overallScorePercentageLabel.setText(String.format("%.0f%%", result.getOverallScore()));
        correctRatioLabel.setText(String.format("%d / %d Correct", result.getCorrectAnswers(), result.getTotalQuestions()));

        performanceTierBadge.setText(result.getPerformanceTier());
        if (result.getOverallScore() >= 80.0) {
            performanceTierBadge.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;");
        } else if (result.getOverallScore() >= 60.0) {
            performanceTierBadge.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100;");
        } else {
            performanceTierBadge.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #C62828;");
        }

        // Summary disclaimer
        alignmentSummaryLabel.setText(String.format(
                "Your current demonstrated skill profile aligns %s with %s based on %d of %d correct responses.",
                result.getOverallScore() >= 80.0 ? "strongly" : (result.getOverallScore() >= 60.0 ? "moderately" : "foundational-level"),
                result.getSelectedCareerTrack(),
                result.getCorrectAnswers(),
                result.getTotalQuestions()
        ));

        renderSkillBreakdown(result.getSkillProfile().getSkillResults());
    }

    private void renderSkillBreakdown(List<SkillResult> skillResults) {
        skillsBreakdownContainer.getChildren().clear();

        for (SkillResult sr : skillResults) {
            VBox card = new VBox(8);
            card.getStyleClass().add("skill-result-card");
            card.setPadding(new Insets(14, 18, 14, 18));

            HBox header = new HBox(12);
            header.setAlignment(Pos.CENTER_LEFT);

            Label skillName = new Label(sr.getSkill());
            skillName.getStyleClass().add("skill-name-label");

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label scoreText = new Label(sr.getFormattedScore());
            scoreText.getStyleClass().add("skill-score-text");

            Label classBadge = new Label(sr.getClassification());
            classBadge.getStyleClass().add("tier-badge");
            if ("Strong".equalsIgnoreCase(sr.getClassification())) {
                classBadge.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;");
            } else if ("Developing".equalsIgnoreCase(sr.getClassification())) {
                classBadge.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100;");
            } else {
                classBadge.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #D84315;");
            }

            header.getChildren().addAll(skillName, spacer, scoreText, classBadge);

            // Progress bar
            ProgressBar pb = new ProgressBar(sr.getScorePercentage() / 100.0);
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.setPrefHeight(8.0);

            if ("Strong".equalsIgnoreCase(sr.getClassification())) {
                pb.getStyleClass().add("progress-bar-met");
            } else if ("Developing".equalsIgnoreCase(sr.getClassification())) {
                pb.getStyleClass().add("progress-bar-required");
            } else {
                pb.getStyleClass().add("progress-bar-gap");
            }

            card.getChildren().addAll(header, pb);
            skillsBreakdownContainer.getChildren().add(card);
        }
    }

    @FXML
    private void handleRetakeQuiz() {
        String career = AppState.getInstance().getCurrentStudent().getTargetCareer();
        AppState.getInstance().startNewQuiz(career);
        SceneManager.showQuizScreen();
    }

    @FXML
    private void handleViewCareerFit() {
        SceneManager.showCareerFitScreen();
    }
}
