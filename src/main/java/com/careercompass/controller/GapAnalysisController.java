package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.Skill;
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
 * Controller for Skill-Gap Analysis results screen.
 * Compares current assessed level vs required benchmark with color-coded gap highlights.
 */
public class GapAnalysisController {

    @FXML
    private Label targetCareerLabel;

    @FXML
    private Label totalSkillsCountLabel;

    @FXML
    private Label gapsCountLabel;

    @FXML
    private Label metCountLabel;

    @FXML
    private VBox comparisonContainer;

    @FXML
    public void initialize() {
        String career = AppState.getInstance().getCurrentStudent().getTargetCareer();
        targetCareerLabel.setText("Benchmark Comparison: " + career);

        populateGapAnalysis();
    }

    private void populateGapAnalysis() {
        comparisonContainer.getChildren().clear();
        List<Skill> skills = AppState.getInstance().getSkills();

        int totalCount = skills.size();
        int gapsCount = 0;
        int metCount = 0;

        for (Skill skill : skills) {
            boolean isGap = skill.isBelowRequired();
            if (isGap) {
                gapsCount++;
            } else {
                metCount++;
            }

            VBox row = createComparisonCard(skill);
            comparisonContainer.getChildren().add(row);
        }

        totalSkillsCountLabel.setText(String.valueOf(totalCount));
        gapsCountLabel.setText(String.valueOf(gapsCount));
        metCountLabel.setText(String.valueOf(metCount));
    }

    private VBox createComparisonCard(Skill skill) {
        VBox card = new VBox(10);
        card.getStyleClass().add("gap-item-card");
        card.setPadding(new Insets(16, 20, 16, 20));

        // Top line: Name, Category, Gap Badge
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(skill.getName());
        nameLabel.getStyleClass().add("skill-name-label");

        Label catBadge = new Label(skill.getCategory());
        catBadge.getStyleClass().add("category-badge");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(skill.getGapStatus());
        if (skill.isBelowRequired()) {
            statusBadge.getStyleClass().add("badge-gap-warning"); // orange/red highlight
        } else {
            statusBadge.getStyleClass().add("badge-gap-met");     // green highlight
        }

        header.getChildren().addAll(nameLabel, catBadge, spacer, statusBadge);

        // Comparative Bars
        // Bar 1: Your Level
        HBox userBarRow = new HBox(12);
        userBarRow.setAlignment(Pos.CENTER_LEFT);
        Label userLabel = new Label("Your Level (" + skill.getCurrentLevel() + "/5):");
        userLabel.getStyleClass().add("level-indicator-label");
        userLabel.setPrefWidth(140);

        ProgressBar userBar = new ProgressBar((double) skill.getCurrentLevel() / 5.0);
        userBar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(userBar, Priority.ALWAYS);
        if (skill.isBelowRequired()) {
            userBar.getStyleClass().add("progress-bar-gap"); // Orange/red styled
        } else {
            userBar.getStyleClass().add("progress-bar-met"); // Green styled
        }

        Label userValLabel = new Label(Skill.getLevelLabel(skill.getCurrentLevel()));
        userValLabel.getStyleClass().add("level-sub-label");
        userValLabel.setPrefWidth(120);
        userBarRow.getChildren().addAll(userLabel, userBar, userValLabel);

        // Bar 2: Required Benchmark Level
        HBox reqBarRow = new HBox(12);
        reqBarRow.setAlignment(Pos.CENTER_LEFT);
        Label reqLabel = new Label("Required Level (" + skill.getRequiredLevel() + "/5):");
        reqLabel.getStyleClass().add("level-indicator-label");
        reqLabel.setPrefWidth(140);

        ProgressBar reqBar = new ProgressBar((double) skill.getRequiredLevel() / 5.0);
        reqBar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(reqBar, Priority.ALWAYS);
        reqBar.getStyleClass().add("progress-bar-required"); // Navy blue styled

        Label reqValLabel = new Label(Skill.getLevelLabel(skill.getRequiredLevel()));
        reqValLabel.getStyleClass().add("level-sub-label");
        reqValLabel.setPrefWidth(120);
        reqBarRow.getChildren().addAll(reqLabel, reqBar, reqValLabel);

        card.getChildren().addAll(header, userBarRow, reqBarRow);
        return card;
    }

    @FXML
    private void handleBack() {
        SceneManager.showSkillAssessmentScreen();
    }

    @FXML
    private void handleContinue() {
        // TODO: Pass gap analysis matrix to predictive ML engine
        SceneManager.showReadinessScreen();
    }
}
