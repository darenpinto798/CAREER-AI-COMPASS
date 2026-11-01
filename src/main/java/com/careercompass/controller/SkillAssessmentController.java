package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.Skill;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the Skill Assessment screen.
 * Displays 6-8 core skills with interactive 1-5 proficiency sliders.
 */
public class SkillAssessmentController {

    @FXML
    private Label careerHeaderLabel;

    @FXML
    private Label assessmentSubLabel;

    @FXML
    private VBox skillsContainer;

    private final List<SkillRowBinding> bindings = new ArrayList<>();

    private static class SkillRowBinding {
        Skill skill;
        Slider slider;

        SkillRowBinding(Skill skill, Slider slider) {
            this.skill = skill;
            this.slider = slider;
        }
    }

    @FXML
    public void initialize() {
        String studentName = AppState.getInstance().getCurrentStudent().getName();
        String career = AppState.getInstance().getCurrentStudent().getTargetCareer();

        careerHeaderLabel.setText("Skill Assessment for " + career);
        assessmentSubLabel.setText("Candidate: " + studentName + " • Self-rate your proficiency from Novice (1) to Expert (5)");

        loadSkillsList();
    }

    private void loadSkillsList() {
        skillsContainer.getChildren().clear();
        bindings.clear();

        List<Skill> skills = AppState.getInstance().getSkills();
        for (Skill skill : skills) {
            VBox skillCard = createSkillCard(skill);
            skillsContainer.getChildren().add(skillCard);
        }
    }

    private VBox createSkillCard(Skill skill) {
        VBox card = new VBox(10);
        card.getStyleClass().add("skill-item-card");
        card.setPadding(new Insets(16, 20, 16, 20));

        // Top Row: Skill Name & Category Badge
        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(skill.getName());
        nameLabel.getStyleClass().add("skill-name-label");

        Label categoryBadge = new Label(skill.getCategory());
        categoryBadge.getStyleClass().add("category-badge");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label ratingLabel = new Label(Skill.getLevelLabel(skill.getCurrentLevel()));
        ratingLabel.getStyleClass().add("rating-value-label");

        topRow.getChildren().addAll(nameLabel, categoryBadge, spacer, ratingLabel);

        // Description
        Label descLabel = new Label(skill.getDescription());
        descLabel.getStyleClass().add("skill-desc-label");
        descLabel.setWrapText(true);

        // Slider control (1 to 5)
        Slider slider = new Slider(1, 5, skill.getCurrentLevel());
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.getStyleClass().add("proficiency-slider");

        // Live update label as user adjusts proficiency
        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int intVal = newVal.intValue();
            ratingLabel.setText(Skill.getLevelLabel(intVal));
            // Update color accents depending on level
            if (intVal >= 4) {
                ratingLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            } else if (intVal >= 3) {
                ratingLabel.setStyle("-fx-text-fill: #2B2A6B; -fx-font-weight: bold;");
            } else {
                ratingLabel.setStyle("-fx-text-fill: #E65100; -fx-font-weight: bold;");
            }
        });

        // Legend scale marks
        HBox scaleLegend = new HBox();
        scaleLegend.setAlignment(Pos.CENTER);
        scaleLegend.getStyleClass().add("scale-legend");
        Label l1 = new Label("1: Novice");
        Label l2 = new Label("2: Beginner");
        Label l3 = new Label("3: Intermediate");
        Label l4 = new Label("4: Advanced");
        Label l5 = new Label("5: Expert");
        l1.getStyleClass().add("legend-item");
        l2.getStyleClass().add("legend-item");
        l3.getStyleClass().add("legend-item");
        l4.getStyleClass().add("legend-item");
        l5.getStyleClass().add("legend-item");

        HBox s1 = new HBox(); HBox.setHgrow(s1, Priority.ALWAYS);
        HBox s2 = new HBox(); HBox.setHgrow(s2, Priority.ALWAYS);
        HBox s3 = new HBox(); HBox.setHgrow(s3, Priority.ALWAYS);
        HBox s4 = new HBox(); HBox.setHgrow(s4, Priority.ALWAYS);
        scaleLegend.getChildren().addAll(l1, s1, l2, s2, l3, s3, l4, s4, l5);

        card.getChildren().addAll(topRow, descLabel, slider, scaleLegend);

        bindings.add(new SkillRowBinding(skill, slider));
        return card;
    }

    @FXML
    private void handleBack() {
        SceneManager.showProfileScreen();
    }

    @FXML
    private void handleSubmit() {
        // Collect updated values from sliders
        for (SkillRowBinding binding : bindings) {
            int level = (int) Math.round(binding.slider.getValue());
            binding.skill.setCurrentLevel(level);
        }

        // Save updated skills to shared state
        // TODO: Send assessed skill vectors to AI scoring pipeline
        AppState.getInstance().setSkills(AppState.getInstance().getSkills());

        // Navigate to Screen 3: Skill-Gap Analysis
        SceneManager.showGapAnalysisScreen();
    }
}
