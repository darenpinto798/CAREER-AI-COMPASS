package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.CareerFit;
import com.careercompass.model.QuizResult;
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
 * Controller for Career Fit Analysis & Cross-Career Ranking screen.
 * Displays demonstrated alignment for selected career and compares demonstrated
 * SkillProfile across all 8 career tracks using career_skill_weights.csv.
 */
public class CareerFitController {

    @FXML
    private Label targetCareerTitleLabel;

    @FXML
    private Label targetFitScoreLabel;

    @FXML
    private Label targetFitStatementLabel;

    @FXML
    private Label candidateSubLabel;

    @FXML
    private VBox rankingContainer;

    @FXML
    public void initialize() {
        QuizResult result = AppState.getInstance().getLatestQuizResult();
        if (result == null) {
            SceneManager.showProfileScreen();
            return;
        }

        candidateSubLabel.setText("Candidate: " + result.getCandidateName() +
                " • Demonstrated Fit evaluated against 8 industry career tracks");

        CareerFit targetFit = result.getTargetCareerFit();
        String selectedCareer = result.getSelectedCareerTrack();

        targetCareerTitleLabel.setText("Selected Interest: " + selectedCareer);

        if (targetFit != null) {
            targetFitScoreLabel.setText(targetFit.getFormattedFitScore() + " Fit Match");

            String alignmentDescriptor;
            if (targetFit.getFitScore() >= 80.0) {
                alignmentDescriptor = "strongly";
            } else if (targetFit.getFitScore() >= 60.0) {
                alignmentDescriptor = "moderately";
            } else if (targetFit.getFitScore() >= 40.0) {
                alignmentDescriptor = "at a foundational level";
            } else {
                alignmentDescriptor = "with significant growth opportunities";
            }

            targetFitStatementLabel.setText(String.format(
                    "Your current demonstrated skill profile aligns %s with %s (%s). " +
                    "Demonstrated score derived from weighted skill performance across verified assessment questions.",
                    alignmentDescriptor, selectedCareer, targetFit.getFormattedFitScore()
            ));
        }

        renderCrossCareerRankings(result.getCareerRankings(), selectedCareer);
    }

    private void renderCrossCareerRankings(List<CareerFit> rankings, String selectedCareer) {
        rankingContainer.getChildren().clear();

        for (int i = 0; i < rankings.size(); i++) {
            CareerFit cf = rankings.get(i);
            int rank = i + 1;

            VBox rowCard = new VBox(8);
            rowCard.getStyleClass().add("gap-item-card");
            rowCard.setPadding(new Insets(12, 18, 12, 18));

            if (cf.isTargetCareer()) {
                rowCard.setStyle("-fx-border-color: #2B2A6B; -fx-border-width: 1.5px; -fx-background-color: #FAFBFD;");
            }

            // Top row: Rank, Career Name, Target pill, Fit Score, Alignment Badge
            HBox topRow = new HBox(12);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label rankBadge = new Label("#" + rank);
            rankBadge.getStyleClass().add("option-letter-badge");
            if (rank == 1) {
                rankBadge.setStyle("-fx-background-color: #2B2A6B; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
            }

            Label careerLabel = new Label(cf.getCareerTrack());
            careerLabel.getStyleClass().add("skill-name-label");

            if (cf.isTargetCareer()) {
                Label targetBadge = new Label("Selected Interest");
                targetBadge.getStyleClass().add("category-badge");
                topRow.getChildren().addAll(rankBadge, careerLabel, targetBadge);
            } else {
                topRow.getChildren().addAll(rankBadge, careerLabel);
            }

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label scoreLabel = new Label(cf.getFormattedFitScore());
            scoreLabel.getStyleClass().add("kpi-number-accent");
            scoreLabel.setStyle("-fx-font-size: 16px;");

            Label tierBadge = new Label(cf.getAlignmentTier());
            tierBadge.getStyleClass().add("tier-badge");
            if (cf.getFitScore() >= 75.0) {
                tierBadge.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;");
            } else if (cf.getFitScore() >= 60.0) {
                tierBadge.setStyle("-fx-background-color: #E8EAF6; -fx-text-fill: #283593;");
            } else if (cf.getFitScore() >= 45.0) {
                tierBadge.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100;");
            } else {
                tierBadge.setStyle("-fx-background-color: #F5F5F5; -fx-text-fill: #757575;");
            }

            topRow.getChildren().addAll(spacer, scoreLabel, tierBadge);

            // Progress bar
            ProgressBar pb = new ProgressBar(cf.getFitScore() / 100.0);
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.setPrefHeight(8.0);
            if (cf.getFitScore() >= 75.0) {
                pb.getStyleClass().add("progress-bar-met");
            } else if (cf.getFitScore() >= 50.0) {
                pb.getStyleClass().add("progress-bar-required");
            } else {
                pb.getStyleClass().add("progress-bar-gap");
            }

            // Sub info: Skill coverage
            HBox metaRow = new HBox(8);
            metaRow.setAlignment(Pos.CENTER_LEFT);
            Label coverageLabel = new Label(cf.getCoverageDescription());
            coverageLabel.getStyleClass().add("level-sub-label");
            metaRow.getChildren().add(coverageLabel);

            rowCard.getChildren().addAll(topRow, pb, metaRow);
            rankingContainer.getChildren().add(rowCard);
        }
    }

    @FXML
    private void handleBackToResults() {
        SceneManager.showQuizResultsScreen();
    }

    @FXML
    private void handleRetakeQuiz() {
        String career = AppState.getInstance().getCurrentStudent().getTargetCareer();
        AppState.getInstance().startNewQuiz(career);
        SceneManager.showQuizScreen();
    }

    @FXML
    private void handleViewRoadmap() {
        SceneManager.showRoadmapScreen();
    }

    @FXML
    private void handleNewProfile() {
        SceneManager.showProfileScreen();
    }
}
