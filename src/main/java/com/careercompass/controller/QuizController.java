package com.careercompass.controller;

import com.careercompass.data.QuizEngine;
import com.careercompass.model.AnswerOption;
import com.careercompass.model.AppState;
import com.careercompass.model.QuizQuestion;
import com.careercompass.model.QuizResult;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the Career-Specific Objective Quiz screen.
 * Displays balanced 20-question quiz with randomized options, navigation controls,
 * answer preservation, and rigorous validation.
 */
public class QuizController {

    @FXML
    private Label careerTrackLabel;

    @FXML
    private Label candidateSubLabel;

    @FXML
    private Label questionCounterLabel;

    @FXML
    private ProgressBar quizProgressBar;

    @FXML
    private Label skillTagLabel;

    @FXML
    private Label difficultyTagLabel;

    @FXML
    private Label questionTextLabel;

    @FXML
    private VBox optionsContainer;

    @FXML
    private Button prevButton;

    @FXML
    private Button nextButton;

    @FXML
    private Button finishButton;

    @FXML
    private Label validationMessageLabel;

    private QuizEngine quizEngine;
    private int currentQuestionIndex = 0;
    private final List<HBox> optionCardNodes = new ArrayList<>();

    @FXML
    public void initialize() {
        this.quizEngine = AppState.getInstance().getCurrentQuizEngine();

        // If no active quiz engine exists, start one with default target career
        if (this.quizEngine == null) {
            String career = AppState.getInstance().getCurrentStudent() != null
                    ? AppState.getInstance().getCurrentStudent().getTargetCareer()
                    : "Cybersecurity";
            this.quizEngine = AppState.getInstance().startNewQuiz(career);
        }

        careerTrackLabel.setText(quizEngine.getCareerTrack() + " Assessment Quiz");
        candidateSubLabel.setText("Candidate: " + quizEngine.getCandidateName() +
                " • 20 objective questions measuring verified competency");

        currentQuestionIndex = 0;
        displayQuestion(currentQuestionIndex);
    }

    private void displayQuestion(int index) {
        if (index < 0 || index >= quizEngine.getQuestionCount()) {
            return;
        }

        this.currentQuestionIndex = index;
        QuizQuestion qq = quizEngine.getQuestion(index);

        // Update progress & header details
        questionCounterLabel.setText(String.format("Question %d of %d", index + 1, quizEngine.getQuestionCount()));
        quizProgressBar.setProgress((double) (index + 1) / quizEngine.getQuestionCount());

        skillTagLabel.setText(qq.getQuestion().getSkill());
        difficultyTagLabel.setText(qq.getQuestion().getDifficulty());

        // Color badge based on difficulty
        if ("Hard".equalsIgnoreCase(qq.getQuestion().getDifficulty())) {
            difficultyTagLabel.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #C62828;");
        } else if ("Medium".equalsIgnoreCase(qq.getQuestion().getDifficulty())) {
            difficultyTagLabel.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100;");
        } else {
            difficultyTagLabel.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;");
        }

        questionTextLabel.setText(qq.getQuestion().getQuestionText());

        // Clear validation message
        clearValidationMessage();

        // Render 4 answer choices
        renderOptions(qq);

        // Update navigation buttons
        prevButton.setVisible(index > 0);
        prevButton.setDisable(index == 0);

        boolean isLast = index == quizEngine.getQuestionCount() - 1;
        nextButton.setVisible(!isLast);
        nextButton.setManaged(!isLast);

        finishButton.setVisible(isLast);
        finishButton.setManaged(isLast);
    }

    private void renderOptions(QuizQuestion qq) {
        optionsContainer.getChildren().clear();
        optionCardNodes.clear();

        List<AnswerOption> options = qq.getShuffledOptions();
        Integer selectedIndex = qq.getUserSelectedOptionIndex();

        char[] labels = {'A', 'B', 'C', 'D'};

        for (int i = 0; i < options.size(); i++) {
            final int optionIndex = i;
            AnswerOption opt = options.get(i);

            HBox card = new HBox(12);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new Insets(14, 18, 14, 18));
            card.getStyleClass().add("quiz-option-card");

            Label letterBadge = new Label(String.valueOf(labels[i]));
            letterBadge.getStyleClass().add("option-letter-badge");

            Label optionText = new Label(opt.getText());
            optionText.getStyleClass().add("option-text-label");
            optionText.setWrapText(true);
            HBox.setHgrow(optionText, Priority.ALWAYS);

            card.getChildren().addAll(letterBadge, optionText);

            // If user previously selected this option, restore visual highlighting
            if (selectedIndex != null && selectedIndex == optionIndex) {
                card.getStyleClass().add("quiz-option-selected");
                letterBadge.getStyleClass().add("badge-selected");
            }

            // Click listener: record selection without automatically advancing
            card.setOnMouseClicked(e -> selectOption(optionIndex));

            optionCardNodes.add(card);
            optionsContainer.getChildren().add(card);
        }
    }

    private void selectOption(int optionIndex) {
        // Save to quiz engine
        quizEngine.recordAnswer(currentQuestionIndex, optionIndex);

        // Update visual highlighting across option cards
        for (int i = 0; i < optionCardNodes.size(); i++) {
            HBox card = optionCardNodes.get(i);
            Label letterBadge = (Label) card.getChildren().get(0);

            card.getStyleClass().remove("quiz-option-selected");
            letterBadge.getStyleClass().remove("badge-selected");

            if (i == optionIndex) {
                card.getStyleClass().add("quiz-option-selected");
                letterBadge.getStyleClass().add("badge-selected");
            }
        }

        clearValidationMessage();
    }

    @FXML
    private void handlePrevious() {
        if (currentQuestionIndex > 0) {
            displayQuestion(currentQuestionIndex - 1);
        }
    }

    @FXML
    private void handleNext() {
        // Validation: current question must be answered
        if (!quizEngine.isQuestionAnswered(currentQuestionIndex)) {
            showValidationMessage("Please select an answer choice before advancing to the next question.");
            return;
        }

        if (currentQuestionIndex < quizEngine.getQuestionCount() - 1) {
            displayQuestion(currentQuestionIndex + 1);
        }
    }

    @FXML
    private void handleFinish() {
        // Validation: all 20 questions must be answered
        if (!quizEngine.areAllQuestionsAnswered()) {
            List<Integer> unanswered = quizEngine.getUnansweredQuestionIndices();
            showValidationMessage(String.format(
                    "Incomplete assessment! You have %d unanswered question(s). Please answer all 20 questions.",
                    unanswered.size()));
            // Jump to the first unanswered question
            displayQuestion(unanswered.get(0));
            return;
        }

        // Evaluate quiz and generate verified SkillProfile & Cross-Career Rankings
        QuizResult result = quizEngine.evaluateQuiz();
        AppState.getInstance().setLatestQuizResult(result);

        // Navigate to Screen 3: Quiz Results & Skill Profile
        SceneManager.showQuizResultsScreen();
    }

    private void showValidationMessage(String message) {
        validationMessageLabel.setText(message);
        validationMessageLabel.setVisible(true);
        validationMessageLabel.setManaged(true);
    }

    private void clearValidationMessage() {
        validationMessageLabel.setText("");
        validationMessageLabel.setVisible(false);
        validationMessageLabel.setManaged(false);
    }
}
