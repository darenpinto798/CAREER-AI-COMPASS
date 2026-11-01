package com.careercompass.ui;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * SceneManager utility class coordinating screen transitions, master layout,
 * window controls, and responsive top breadcrumb/step navigation for the objective assessment flow.
 */
public class SceneManager {

    public enum Screen {
        PROFILE("Student Profile", "/com/careercompass/view/profile-view.fxml", 1, "Profile", "Profile"),
        QUIZ("Objective Quiz", "/com/careercompass/view/quiz-view.fxml", 2, "Quiz", "Quiz"),
        RESULTS("Quiz Results & Skills", "/com/careercompass/view/quiz-results-view.fxml", 3, "Results", "Results"),
        CAREER_FIT("Career Fit & Ranking", "/com/careercompass/view/career-fit-view.fxml", 4, "Career Fit", "Fit"),
        ROADMAP("Personalized Roadmap", "/com/careercompass/view/roadmap-view.fxml", 5, "Roadmap", "Roadmap");

        private final String title;
        private final String fxmlPath;
        private final int stepNumber;
        private final String shortTitle;
        private final String compactTitle;

        Screen(String title, String fxmlPath, int stepNumber, String shortTitle, String compactTitle) {
            this.title = title;
            this.fxmlPath = fxmlPath;
            this.stepNumber = stepNumber;
            this.shortTitle = shortTitle;
            this.compactTitle = compactTitle;
        }

        public String getTitle() {
            return title;
        }

        public String getFxmlPath() {
            return fxmlPath;
        }

        public int getStepNumber() {
            return stepNumber;
        }

        public String getShortTitle() {
            return shortTitle;
        }

        public String getCompactTitle() {
            return compactTitle;
        }
    }

    private static Stage primaryStage;
    private static BorderPane rootLayout;
    private static Scene mainScene;
    private static Screen currentScreen = Screen.PROFILE;

    // References to dynamically responsive header elements
    private static HBox currentTopBar;
    private static Label currentBrandSubtitle;
    private static HBox currentStepsBox;
    private static final List<Button> currentStepButtons = new ArrayList<>();
    private static final List<Label> currentStepArrows = new ArrayList<>();
    private static Button currentBtnMaxRestore;

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("CareerCompass AI — Objective Skill Assessment & Career Fit");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setWidth(1080);
        primaryStage.setHeight(760);

        // Application taskbar & window icon
        try {
            InputStream iconStream = SceneManager.class.getResourceAsStream("/com/careercompass/images/careercompass-emblem.png");
            if (iconStream != null) {
                primaryStage.getIcons().add(new Image(iconStream));
            }
        } catch (Exception ignored) {
        }

        rootLayout = new BorderPane();
        rootLayout.getStyleClass().add("app-root");

        mainScene = new Scene(rootLayout);
        String css = SceneManager.class.getResource("/com/careercompass/styles/style.css").toExternalForm();
        mainScene.getStylesheets().add(css);

        // Responsive header resizing on window size change
        mainScene.widthProperty().addListener((obs, oldVal, newVal) -> {
            applyResponsiveHeader(newVal.doubleValue());
        });

        // Stage maximize state listener for the Maximize/Restore button
        primaryStage.maximizedProperty().addListener((obs, oldVal, isMax) -> {
            if (currentBtnMaxRestore != null) {
                currentBtnMaxRestore.setText(isMax ? "❐" : "□");
                currentBtnMaxRestore.setTooltip(new Tooltip(isMax ? "Restore Window" : "Maximize Window"));
            }
        });

        primaryStage.setScene(mainScene);
        showScreen(Screen.PROFILE);
        primaryStage.show();
    }

    public static void showScreen(Screen screen) {
        currentScreen = screen;
        try {
            // Update Top Navigation Bar
            rootLayout.setTop(createNavigationBar());

            // Load view FXML
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(screen.getFxmlPath()));
            Parent view = loader.load();
            rootLayout.setCenter(view);

            // Apply responsive sizing for current window width immediately
            double initialWidth = (mainScene != null && !Double.isNaN(mainScene.getWidth()) && mainScene.getWidth() > 0)
                    ? mainScene.getWidth()
                    : (primaryStage != null ? primaryStage.getWidth() : 1080.0);
            applyResponsiveHeader(initialWidth);

        } catch (IOException e) {
            System.err.println("Error loading screen: " + screen.name() + " from " + screen.getFxmlPath());
            e.printStackTrace();
        }
    }

    public static void showProfileScreen() {
        showScreen(Screen.PROFILE);
    }

    public static void showQuizScreen() {
        showScreen(Screen.QUIZ);
    }

    public static void showQuizResultsScreen() {
        showScreen(Screen.RESULTS);
    }

    public static void showCareerFitScreen() {
        showScreen(Screen.CAREER_FIT);
    }

    // Aliases for compatibility
    public static void showSkillAssessmentScreen() {
        showQuizScreen();
    }

    public static void showGapAnalysisScreen() {
        showQuizResultsScreen();
    }

    public static void showReadinessScreen() {
        showCareerFitScreen();
    }

    public static void showRoadmapScreen() {
        showScreen(Screen.ROADMAP);
    }

    public static void showProgressDashboardScreen() {
        showCareerFitScreen();
    }

    public static Screen getCurrentScreen() {
        return currentScreen;
    }

    /**
     * Creates modern top navigation bar showing branding, responsive stepper breadcrumbs,
     * and window management controls (Minimize, Maximize/Restore, Close).
     */
    private static VBox createNavigationBar() {
        VBox navContainer = new VBox();
        navContainer.getStyleClass().add("nav-container");

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(16);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.getStyleClass().add("top-bar");
        currentTopBar = topBar;

        // 1. Brand & Logo (Left)
        HBox brandBox = new HBox(10);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(brandBox, Priority.NEVER);

        ImageView logoView = new ImageView();
        try {
            InputStream stream = SceneManager.class.getResourceAsStream("/com/careercompass/images/careercompass-emblem.png");
            if (stream != null) {
                Image logoImg = new Image(stream);
                logoView.setImage(logoImg);
                logoView.setFitWidth(36);
                logoView.setFitHeight(36);
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
                logoView.getStyleClass().add("header-logo-view");
            }
        } catch (Exception e) {
            System.err.println("Could not load header logo: " + e.getMessage());
        }

        VBox brandTitles = new VBox(1);
        brandTitles.setAlignment(Pos.CENTER_LEFT);

        Label brandTitle = new Label("CareerCompass AI");
        brandTitle.getStyleClass().add("brand-title");

        Label brandSubtitle = new Label("Objective Career Readiness Platform");
        brandSubtitle.getStyleClass().add("brand-subtitle");
        currentBrandSubtitle = brandSubtitle;

        brandTitles.getChildren().addAll(brandTitle, brandSubtitle);
        brandBox.getChildren().addAll(logoView, brandTitles);

        // 2. Stepper Breadcrumbs (Center - Flexible)
        HBox stepsBox = new HBox(6);
        stepsBox.setAlignment(Pos.CENTER);
        stepsBox.setMinWidth(0);
        HBox.setHgrow(stepsBox, Priority.ALWAYS);
        currentStepsBox = stepsBox;

        currentStepButtons.clear();
        currentStepArrows.clear();

        Screen[] screens = Screen.values();
        for (int i = 0; i < screens.length; i++) {
            Screen s = screens[i];
            Button stepBtn = new Button((i + 1) + ". " + s.getTitle());
            stepBtn.getStyleClass().add("step-button");

            if (s == currentScreen) {
                stepBtn.getStyleClass().add("step-active");
            } else if (s.getStepNumber() < currentScreen.getStepNumber()) {
                stepBtn.getStyleClass().add("step-completed");
            } else {
                stepBtn.getStyleClass().add("step-upcoming");
            }

            stepBtn.setOnAction(e -> showScreen(s));
            currentStepButtons.add(stepBtn);
            stepsBox.getChildren().add(stepBtn);

            // Add arrow separator between steps
            if (i < screens.length - 1) {
                Label arrow = new Label("→");
                arrow.getStyleClass().add("step-arrow");
                currentStepArrows.add(arrow);
                stepsBox.getChildren().add(arrow);
            }
        }

        // 3. Window Controls (Right - Pinned & Never Clipped)
        HBox windowControls = new HBox(5);
        windowControls.setAlignment(Pos.CENTER_RIGHT);
        windowControls.getStyleClass().add("window-controls-box");
        windowControls.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(windowControls, Priority.NEVER);

        Button btnMin = new Button("—");
        btnMin.getStyleClass().addAll("window-control-btn", "window-control-min");
        btnMin.setTooltip(new Tooltip("Minimize Window"));
        btnMin.setOnAction(e -> {
            if (primaryStage != null) {
                primaryStage.setIconified(true);
            }
        });

        boolean isMax = primaryStage != null && primaryStage.isMaximized();
        Button btnMaxRestore = new Button(isMax ? "❐" : "□");
        btnMaxRestore.getStyleClass().addAll("window-control-btn", "window-control-max");
        btnMaxRestore.setTooltip(new Tooltip(isMax ? "Restore Window" : "Maximize Window"));
        btnMaxRestore.setOnAction(e -> {
            if (primaryStage != null) {
                boolean nextState = !primaryStage.isMaximized();
                primaryStage.setMaximized(nextState);
                btnMaxRestore.setText(nextState ? "❐" : "□");
                btnMaxRestore.setTooltip(new Tooltip(nextState ? "Restore Window" : "Maximize Window"));
            }
        });
        currentBtnMaxRestore = btnMaxRestore;

        Button btnClose = new Button("✕");
        btnClose.getStyleClass().addAll("window-control-btn", "window-control-close");
        btnClose.setTooltip(new Tooltip("Close Application"));
        btnClose.setOnAction(e -> {
            if (primaryStage != null) {
                primaryStage.close();
            }
            Platform.exit();
            System.exit(0);
        });

        windowControls.getChildren().addAll(btnMin, btnMaxRestore, btnClose);

        // Assemble Top Bar
        topBar.getChildren().addAll(brandBox, stepsBox, windowControls);
        navContainer.getChildren().add(topBar);

        return navContainer;
    }

    /**
     * Applies responsive layout adaptations based on window width:
     * - Wide (>= 1180px): Full step titles and full branding subtitle
     * - Medium (920px - 1179px): Short step titles and compact branding subtitle
     * - Compact (< 920px down to 800px): Ultra-compact step titles, hidden subtitle, condensed spacing
     */
    private static void applyResponsiveHeader(double width) {
        if (currentTopBar == null || currentStepsBox == null) {
            return;
        }

        Screen[] screens = Screen.values();

        if (width >= 1180.0) {
            // Wide layout
            currentTopBar.setSpacing(20);
            currentTopBar.setPadding(new Insets(12, 24, 12, 24));

            if (currentBrandSubtitle != null) {
                currentBrandSubtitle.setText("Objective Career Readiness Platform");
                currentBrandSubtitle.setVisible(true);
                currentBrandSubtitle.setManaged(true);
            }

            for (int i = 0; i < currentStepButtons.size() && i < screens.length; i++) {
                Button btn = currentStepButtons.get(i);
                btn.setText((i + 1) + ". " + screens[i].getTitle());
                btn.getStyleClass().remove("step-button-compact");
            }

            for (Label arrow : currentStepArrows) {
                arrow.setText("→");
                arrow.setVisible(true);
                arrow.setManaged(true);
            }

        } else if (width >= 920.0) {
            // Medium layout
            currentTopBar.setSpacing(12);
            currentTopBar.setPadding(new Insets(10, 16, 10, 16));

            if (currentBrandSubtitle != null) {
                currentBrandSubtitle.setText("Career Readiness");
                currentBrandSubtitle.setVisible(true);
                currentBrandSubtitle.setManaged(true);
            }

            for (int i = 0; i < currentStepButtons.size() && i < screens.length; i++) {
                Button btn = currentStepButtons.get(i);
                btn.setText((i + 1) + ". " + screens[i].getShortTitle());
                btn.getStyleClass().remove("step-button-compact");
            }

            for (Label arrow : currentStepArrows) {
                arrow.setText("→");
                arrow.setVisible(true);
                arrow.setManaged(true);
            }

        } else {
            // Compact layout (< 920px down to 800px)
            currentTopBar.setSpacing(8);
            currentTopBar.setPadding(new Insets(8, 12, 8, 12));

            if (currentBrandSubtitle != null) {
                currentBrandSubtitle.setVisible(false);
                currentBrandSubtitle.setManaged(false);
            }

            for (int i = 0; i < currentStepButtons.size() && i < screens.length; i++) {
                Button btn = currentStepButtons.get(i);
                btn.setText((i + 1) + ". " + screens[i].getCompactTitle());
                if (!btn.getStyleClass().contains("step-button-compact")) {
                    btn.getStyleClass().add("step-button-compact");
                }
            }

            for (Label arrow : currentStepArrows) {
                arrow.setText("›");
                arrow.setVisible(true);
                arrow.setManaged(true);
            }
        }
    }
}