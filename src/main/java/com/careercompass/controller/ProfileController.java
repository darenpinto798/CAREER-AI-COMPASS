package com.careercompass.controller;

import com.careercompass.model.AppState;
import com.careercompass.model.Student;
import com.careercompass.ui.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Controller for the Student Profile & Career Track Selection screen.
 * Configured with the 8 standardized career tracks sourced directly from the data.
 */
public class ProfileController {

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> educationComboBox;

    @FXML
    private ComboBox<String> careerComboBox;

    @FXML
    private ComboBox<String> graduationYearComboBox;

    @FXML
    public void initialize() {
        educationComboBox.setItems(FXCollections.observableArrayList(
                "High School Diploma",
                "Undergraduate (B.S. / B.Tech / B.A.)",
                "Graduate (M.S. / M.Tech / MBA)",
                "Ph.D. / Doctorate Candidate",
                "Self-Taught / Coding Bootcamp"
        ));

        // Use the 8 standardized career tracks from data
        List<String> careerTracks = AppState.getInstance().getAvailableCareerTracks();
        careerComboBox.setItems(FXCollections.observableArrayList(careerTracks));

        graduationYearComboBox.setItems(FXCollections.observableArrayList(
                "2024",
                "2025",
                "2026",
                "2027",
                "2028+"
        ));

        // Load existing profile if available
        Student student = AppState.getInstance().getCurrentStudent();
        if (student != null) {
            nameField.setText(student.getName());
            educationComboBox.setValue(student.getEducationLevel());
            if (careerTracks.contains(student.getTargetCareer())) {
                careerComboBox.setValue(student.getTargetCareer());
            } else {
                careerComboBox.getSelectionModel().selectFirst();
            }
            graduationYearComboBox.setValue(student.getTargetYear());
        } else {
            nameField.setText("Alex Morgan");
            educationComboBox.getSelectionModel().select(1);
            careerComboBox.getSelectionModel().selectFirst();
            graduationYearComboBox.setValue("2026");
        }
    }

    @FXML
    private void handleContinue() {
        String name = (nameField.getText() == null || nameField.getText().trim().isEmpty())
                ? "Alex Morgan" : nameField.getText().trim();
        String education = educationComboBox.getValue() != null
                ? educationComboBox.getValue() : "Undergraduate (B.S. Computer Science)";
        String career = careerComboBox.getValue() != null
                ? careerComboBox.getValue() : "Cybersecurity";
        String year = graduationYearComboBox.getValue() != null
                ? graduationYearComboBox.getValue() : "2026";

        Student student = new Student(name, education, career, year);
        AppState.getInstance().setCurrentStudent(student);

        // Start objective quiz session for chosen career
        AppState.getInstance().startNewQuiz(career);

        // Transition to Screen 2: Objective Assessment Quiz
        SceneManager.showQuizScreen();
    }
}
