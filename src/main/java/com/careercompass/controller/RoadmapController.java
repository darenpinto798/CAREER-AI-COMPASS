package com.careercompass.controller;

import com.careercompass.data.PersonalizedRoadmapEngine;
import com.careercompass.data.RecommendationService;
import com.careercompass.data.WeeklyAssessmentEngine;
import com.careercompass.model.*;
import com.careercompass.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.awt.Desktop;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for the Personalized Learning Roadmap screen.
 * Displays target career, assessed skill profile comparison vs benchmarks,
 * weekly learning assessments with formative testing, in-app reminders,
 * skill-aligned course recommendations, and industry certifications.
 */
public class RoadmapController {

    @FXML
    private Label roadmapSubtitleLabel;

    @FXML
    private Label targetCareerLabel;

    @FXML
    private Label careerFitBadge;

    @FXML
    private Label durationBadge;

    @FXML
    private Label personalizationSummaryLabel;

    @FXML
    private Label assessedCountLabel;

    @FXML
    private Label masteredCountLabel;

    @FXML
    private Label gapCountLabel;

    @FXML
    private VBox weeklyReminderContainer;

    @FXML
    private VBox skillProfileContainer;

    @FXML
    private VBox roadmapTimelineContainer;

    @FXML
    private VBox masteredExemptContainer;

    @FXML
    private VBox coursesContainer;

    @FXML
    private VBox certificationsContainer;

    private final RecommendationService recommendationService = new RecommendationService();
    private final WeeklyAssessmentEngine weeklyAssessmentEngine = new WeeklyAssessmentEngine();

    @FXML
    public void initialize() {
        PersonalizedRoadmap roadmap = AppState.getInstance().getLatestRoadmap();
        if (roadmap == null) {
            roadmap = AppState.getInstance().generatePersonalizedRoadmap();
        }
        if (roadmap == null) {
            String targetCareer = (AppState.getInstance().getCurrentStudent() != null
                    && AppState.getInstance().getCurrentStudent().getTargetCareer() != null)
                    ? AppState.getInstance().getCurrentStudent().getTargetCareer() : "Cybersecurity";
            PersonalizedRoadmapEngine engine = new PersonalizedRoadmapEngine();
            roadmap = engine.generateRoadmap(Collections.emptyMap(), targetCareer);
        }

        renderHeader(roadmap);
        renderWeeklyReminderBanner(roadmap);
        renderSkillProfile(roadmap);
        renderRoadmapTimeline(roadmap);
        renderMasteredExemptions(roadmap);
        renderCourseRecommendations(roadmap);
        renderCertificationRecommendations(roadmap);
    }

    private void renderHeader(PersonalizedRoadmap roadmap) {
        String career = roadmap.getCareerTrack();
        targetCareerLabel.setText(career);

        QuizResult result = AppState.getInstance().getLatestQuizResult();
        if (result != null && result.getTargetCareerFit() != null) {
            CareerFit fit = result.getTargetCareerFit();
            careerFitBadge.setText(fit.getFormattedFitScore() + " Fit Match");
        } else {
            careerFitBadge.setText("Evaluated Target");
        }

        int totalWeeks = roadmap.getTotalEstimatedWeeks();
        int totalMonths = Math.max(1, (int) Math.ceil(totalWeeks / 4.0));
        durationBadge.setText(String.format("⏱ %d Weeks (~%d %s)", totalWeeks, totalMonths, totalMonths == 1 ? "Month" : "Months"));

        int assessedCount = roadmap.getAllMilestones().size();
        int masteredCount = roadmap.getMasteredCount();
        int gapCount = roadmap.getGapCount();

        assessedCountLabel.setText(String.valueOf(assessedCount));
        masteredCountLabel.setText(String.valueOf(masteredCount));
        gapCountLabel.setText(String.valueOf(gapCount));

        if (masteredCount > 0) {
            personalizationSummaryLabel.setText(String.format(
                    "Your roadmap is based on your assessment results and focuses on the skills where you have the largest gaps. " +
                    "%d mastered %s met or exceeded required target benchmarks and %s excluded from beginner coursework to optimize your learning velocity.",
                    masteredCount,
                    masteredCount == 1 ? "competency has" : "competencies have",
                    masteredCount == 1 ? "is" : "are"
            ));
        } else {
            personalizationSummaryLabel.setText(
                    "Your roadmap is based on your assessment results and focuses on the skills where you have the largest gaps. " +
                    "All foundational domains are sequenced sequentially to build your readiness from the ground up."
            );
        }
    }

    private static class ActiveWeekInfo {
        final RoadmapMilestone milestone;
        final int weekInMilestone;
        final int overallWeekNumber;

        ActiveWeekInfo(RoadmapMilestone milestone, int weekInMilestone, int overallWeekNumber) {
            this.milestone = milestone;
            this.weekInMilestone = weekInMilestone;
            this.overallWeekNumber = overallWeekNumber;
        }
    }

    private ActiveWeekInfo findActiveWeek(PersonalizedRoadmap roadmap) {
        String career = roadmap.getCareerTrack();
        WeeklyProgressTracker tracker = AppState.getInstance().getWeeklyProgressTracker();
        int overallWeek = 1;

        for (RoadmapMilestone m : roadmap.getActiveLearningPath()) {
            for (int w = 1; w <= m.getEstimatedWeeks(); w++) {
                if (!tracker.isWeekPassed(career, m.getSkill(), w)) {
                    return new ActiveWeekInfo(m, w, overallWeek);
                }
                overallWeek++;
            }
        }
        return null;
    }

    private void renderWeeklyReminderBanner(PersonalizedRoadmap roadmap) {
        weeklyReminderContainer.getChildren().clear();

        ActiveWeekInfo active = findActiveWeek(roadmap);
        String career = roadmap.getCareerTrack();
        WeeklyProgressTracker tracker = AppState.getInstance().getWeeklyProgressTracker();

        HBox banner = new HBox(14);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().add("weekly-reminder-banner");

        if (active != null) {
            boolean isOverdue = tracker.isWeekOverdue(active.overallWeekNumber, career, active.milestone.getSkill(), active.weekInMilestone);
            LocalDate dueDate = tracker.getDueDate(active.overallWeekNumber);
            String formattedDate = dueDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));

            VBox textCol = new VBox(3);
            HBox.setHgrow(textCol, Priority.ALWAYS);

            Label titleLabel = new Label();
            Label descLabel = new Label();
            descLabel.setWrapText(true);

            Button actionBtn = new Button("⚡ Take Assessment (5-Q)");
            actionBtn.getStyleClass().add("btn-take-test");
            actionBtn.setOnAction(e -> openWeeklyAssessmentDialog(career, active.milestone.getSkill(), active.weekInMilestone, active.overallWeekNumber));

            if (isOverdue) {
                banner.getStyleClass().add("weekly-reminder-alert");
                titleLabel.setText("⚠️ Weekly Learning Assessment Due • Week " + active.overallWeekNumber + " (" + active.milestone.getSkill() + ")");
                titleLabel.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #B45309;");
                descLabel.setText("Your weekly learning assessment was due on " + formattedDate + ". Take the 5-question test to verify comprehension and unlock subsequent roadmap milestones.");
                descLabel.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #78350F;");
            } else {
                banner.getStyleClass().add("weekly-reminder-active");
                titleLabel.setText("📅 Current Learning Module • Week " + active.overallWeekNumber + ": " + active.milestone.getSkill());
                titleLabel.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #1E40AF;");
                descLabel.setText("Active study goal for Week " + active.weekInMilestone + " of this milestone. Assessment due on " + formattedDate + ". Take the 5-question check when ready.");
                descLabel.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #1E3A8A;");
            }

            textCol.getChildren().addAll(titleLabel, descLabel);
            banner.getChildren().addAll(textCol, actionBtn);

        } else {
            banner.getStyleClass().add("weekly-reminder-completed");
            VBox textCol = new VBox(3);
            Label title = new Label("🎉 All Weekly Learning Assessments Up to Date!");
            title.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
            Label desc = new Label("You have verified all active roadmap weeks. Review the course recommendations and capstone certifications below.");
            desc.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #166534;");
            textCol.getChildren().addAll(title, desc);
            banner.getChildren().add(textCol);
        }

        weeklyReminderContainer.getChildren().add(banner);
    }

    private void renderSkillProfile(PersonalizedRoadmap roadmap) {
        skillProfileContainer.getChildren().clear();

        for (RoadmapMilestone m : roadmap.getAllMilestones()) {
            VBox card = new VBox(8);
            card.getStyleClass().add("skill-item-card");
            card.setPadding(new Insets(12, 16, 12, 16));

            HBox topRow = new HBox(12);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label skillName = new Label(m.getSkill());
            skillName.getStyleClass().add("skill-name-label");

            double score = m.getDemonstratedScore();
            double target = m.getTargetScore();
            double gap = m.getScoreGap();

            Label statusBadge = new Label();
            String gapText;
            if (score >= target) {
                statusBadge.setText("Strong / Mastered");
                statusBadge.getStyleClass().add("status-mastered");
                gapText = "0% (Benchmark Met)";
            } else if (gap > 25.0) {
                statusBadge.setText("Priority Gap");
                statusBadge.getStyleClass().add("status-priority-gap");
                gapText = String.format("-%.0f%% Deficit", gap);
            } else {
                statusBadge.setText("Developing");
                statusBadge.getStyleClass().add("status-developing");
                gapText = String.format("-%.0f%% Deficit", gap);
            }

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label currentLbl = new Label(String.format("Current: %.0f%%", score));
            currentLbl.getStyleClass().add("skill-score-text");

            Label targetLbl = new Label(String.format("Target: %.0f%%", target));
            targetLbl.getStyleClass().add("subtle-badge");

            Label gapLbl = new Label(gapText);
            gapLbl.getStyleClass().add("legend-item");
            if (score < target) {
                gapLbl.setStyle("-fx-text-fill: #D84315; -fx-font-weight: bold;");
            } else {
                gapLbl.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            }

            topRow.getChildren().addAll(skillName, statusBadge, spacer, currentLbl, targetLbl, gapLbl);

            ProgressBar pb = new ProgressBar(Math.min(1.0, score / 100.0));
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.setPrefHeight(7.0);
            if (score >= target) {
                pb.getStyleClass().add("progress-bar-met");
            } else if (score >= 50.0) {
                pb.getStyleClass().add("progress-bar-required");
            } else {
                pb.getStyleClass().add("progress-bar-gap");
            }

            card.getChildren().addAll(topRow, pb);
            skillProfileContainer.getChildren().add(card);
        }
    }

    private void renderRoadmapTimeline(PersonalizedRoadmap roadmap) {
        roadmapTimelineContainer.getChildren().clear();

        List<RoadmapMilestone> activePath = roadmap.getActiveLearningPath();
        if (activePath.isEmpty()) {
            VBox emptyCard = new VBox(10);
            emptyCard.getStyleClass().add("mastered-exempt-box");
            emptyCard.setAlignment(Pos.CENTER);
            Label title = new Label("🎉 All Core Competencies Mastered!");
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;");
            Label desc = new Label("Your demonstrated assessment scores meet or exceed all industry target benchmarks for "
                    + roadmap.getCareerTrack() + ". You are ready for advanced capstone projects and formal industry certifications.");
            desc.setWrapText(true);
            desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #2E3250;");
            emptyCard.getChildren().addAll(title, desc);
            roadmapTimelineContainer.getChildren().add(emptyCard);
            return;
        }

        int runningWeek = 1;
        int currentMonth = 0;
        String career = roadmap.getCareerTrack();
        WeeklyProgressTracker tracker = AppState.getInstance().getWeeklyProgressTracker();
        ActiveWeekInfo activeWeekInfo = findActiveWeek(roadmap);

        for (RoadmapMilestone m : activePath) {
            int milestoneWeeks = m.getEstimatedWeeks();
            int milestoneStartWeek = runningWeek;
            int milestoneEndWeek = runningWeek + milestoneWeeks - 1;
            int milestoneMonth = ((milestoneStartWeek - 1) / 4) + 1;

            if (milestoneMonth != currentMonth) {
                currentMonth = milestoneMonth;
                HBox monthHeader = new HBox(12);
                monthHeader.setAlignment(Pos.CENTER_LEFT);
                monthHeader.getStyleClass().add("stage-month-header");

                Label monthTitle = new Label("MONTH " + currentMonth);
                monthTitle.getStyleClass().add("stage-month-title");

                Label stageBadge = new Label(m.getStage().toUpperCase() + " STAGE");
                stageBadge.getStyleClass().add("stage-month-badge");

                HBox hspacer = new HBox();
                HBox.setHgrow(hspacer, Priority.ALWAYS);

                Label durationLabel = new Label("Weeks " + milestoneStartWeek + " – " + milestoneEndWeek);
                durationLabel.setStyle("-fx-text-fill: #EAEBF6; -fx-font-size: 11px;");

                monthHeader.getChildren().addAll(monthTitle, stageBadge, hspacer, durationLabel);
                roadmapTimelineContainer.getChildren().add(monthHeader);
            }

            VBox milestoneCard = new VBox(14);
            boolean isLocked = m.getStatus() == RoadmapMilestone.MilestoneStatus.LOCKED_PREREQUISITE;
            if (isLocked) {
                milestoneCard.getStyleClass().add("milestone-box-locked");
            } else {
                milestoneCard.getStyleClass().add("milestone-box-ready");
            }
            milestoneCard.setPadding(new Insets(16, 20, 16, 20));

            HBox headerRow = new HBox(10);
            headerRow.setAlignment(Pos.CENTER_LEFT);

            Label skillTitle = new Label(m.getSkill());
            skillTitle.getStyleClass().add("skill-name-label");

            Label priorityBadge = new Label(m.getBasePriority() + " Priority");
            priorityBadge.getStyleClass().add("category-badge");

            Label statusBadge = new Label();
            if (isLocked) {
                statusBadge.setText("🔒 Prerequisite Required");
                statusBadge.getStyleClass().add("status-priority-gap");
            } else {
                statusBadge.setText("✓ Ready to Learn");
                statusBadge.getStyleClass().add("status-mastered");
            }

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label durationText = new Label("⏱ " + milestoneWeeks + " Weeks");
            durationText.getStyleClass().add("subtle-badge");

            headerRow.getChildren().addAll(skillTitle, priorityBadge, statusBadge, spacer, durationText);
            milestoneCard.getChildren().add(headerRow);

            if (isLocked) {
                HBox lockAlert = new HBox(10);
                lockAlert.setAlignment(Pos.CENTER_LEFT);
                lockAlert.setStyle("-fx-background-color: #FFF3E0; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-border-color: #FFE0B2; -fx-border-radius: 6px;");
                Label lockIcon = new Label("⚠️");
                Label lockMsg = new Label("Prerequisite Dependency: Requires mastery in ["
                        + String.join(", ", m.getUnmetPrerequisites())
                        + "] before beginning this module.");
                lockMsg.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #E65100; -fx-font-weight: 600;");
                lockMsg.setWrapText(true);
                lockAlert.getChildren().addAll(lockIcon, lockMsg);
                milestoneCard.getChildren().add(lockAlert);
            }

            VBox weeksBox = new VBox(8);
            List<String> topics = m.getRecommendedTopics();
            int numTopics = topics.size();

            for (int w = 1; w <= milestoneWeeks; w++) {
                int currentWeekNum = milestoneStartWeek + w - 1;
                boolean isPassed = tracker.isWeekPassed(career, m.getSkill(), w);
                WeeklyAssessmentResult res = tracker.getResult(career, m.getSkill(), w);
                boolean isActiveWeek = (activeWeekInfo != null && activeWeekInfo.overallWeekNumber == currentWeekNum);

                HBox weekCard = new HBox(12);
                weekCard.setAlignment(Pos.CENTER_LEFT);
                weekCard.getStyleClass().add(w < milestoneWeeks ? "week-item-card" : "deliverable-card");

                Label weekBadge = new Label(w < milestoneWeeks ? "Week " + currentWeekNum : "Week " + currentWeekNum + " • Milestone");
                weekBadge.getStyleClass().add(w < milestoneWeeks ? "week-badge" : "status-mastered");

                VBox detailsBox = new VBox(2);
                HBox.setHgrow(detailsBox, Priority.ALWAYS);

                if (w < milestoneWeeks) {
                    String topicText;
                    if (numTopics > 0) {
                        int regularWeeks = milestoneWeeks - 1;
                        int startIdx = (w - 1) * numTopics / regularWeeks;
                        int endIdx = w * numTopics / regularWeeks;
                        if (startIdx < numTopics) {
                            endIdx = Math.min(numTopics, Math.max(startIdx + 1, endIdx));
                            topicText = String.join(" • ", topics.subList(startIdx, endIdx));
                        } else {
                            topicText = topics.get(topics.size() - 1);
                        }
                    } else {
                        topicText = "Core domain study and practical guided exercises";
                    }

                    Label topicLbl = new Label(topicText);
                    topicLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #1D1E3A;");
                    topicLbl.setWrapText(true);

                    Label topicSub = new Label("Guided study, lab exercises, and conceptual reinforcement");
                    topicSub.getStyleClass().add("legend-item");
                    detailsBox.getChildren().addAll(topicLbl, topicSub);
                } else {
                    Label delivTitle = new Label("🎯 Practical Milestone Deliverable");
                    delivTitle.getStyleClass().add("deliverable-title");

                    Label delivDesc = new Label(m.getMilestoneGoal());
                    delivDesc.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #1D1E3A; -fx-font-weight: 600;");
                    delivDesc.setWrapText(true);

                    detailsBox.getChildren().addAll(delivTitle, delivDesc);
                }

                // Assessment Action Badge/Button for each week
                Node assessmentNode;
                final int finalW = w;
                final int finalWeekNum = currentWeekNum;
                if (isPassed) {
                    Label passBadge = new Label(String.format("✓ Verified (%.0f%%)", res.getScorePercentage()));
                    passBadge.getStyleClass().add("status-mastered");
                    assessmentNode = passBadge;
                } else if (isActiveWeek) {
                    Button testBtn = new Button("⚡ Take Assessment (5-Q)");
                    testBtn.getStyleClass().add("btn-take-test");
                    testBtn.setOnAction(e -> openWeeklyAssessmentDialog(career, m.getSkill(), finalW, finalWeekNum));
                    assessmentNode = testBtn;
                } else if (res != null && !res.isPassed()) {
                    Button retakeBtn = new Button(String.format("⚠️ Retake (%.0f%%)", res.getScorePercentage()));
                    retakeBtn.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 6px; -fx-cursor: hand;");
                    retakeBtn.setOnAction(e -> openWeeklyAssessmentDialog(career, m.getSkill(), finalW, finalWeekNum));
                    assessmentNode = retakeBtn;
                } else {
                    Label lockBadge = new Label("🔒 Pending Preceding Week");
                    lockBadge.getStyleClass().add("subtle-badge");
                    assessmentNode = lockBadge;
                }

                weekCard.getChildren().addAll(weekBadge, detailsBox, assessmentNode);
                weeksBox.getChildren().add(weekCard);
            }

            milestoneCard.getChildren().add(weeksBox);
            roadmapTimelineContainer.getChildren().add(milestoneCard);

            runningWeek += milestoneWeeks;
        }
    }

    private void renderMasteredExemptions(PersonalizedRoadmap roadmap) {
        masteredExemptContainer.getChildren().clear();

        List<RoadmapMilestone> mastered = roadmap.getMasteredMilestones();
        if (mastered.isEmpty()) return;

        int savedWeeks = mastered.stream().mapToInt(RoadmapMilestone::getEstimatedWeeks).sum();

        VBox box = new VBox(10);
        box.getStyleClass().add("mastered-exempt-box");

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("✓");
        icon.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;");

        Label title = new Label("Mastered Competencies & Exempted Modules (" + mastered.size() + " Skills)");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label savedBadge = new Label("⚡ Saved " + savedWeeks + " Weeks of Study");
        savedBadge.getStyleClass().add("status-mastered");

        titleRow.getChildren().addAll(icon, title, spacer, savedBadge);

        Label desc = new Label(
                "Based on your demonstrated quiz scores, you already meet or exceed the target benchmarks for the skills below. " +
                "Beginner coursework for these skills has been skipped so you can focus 100% of your time on closing your active skill gaps."
        );
        desc.getStyleClass().add("info-banner-text");
        desc.setWrapText(true);

        FlowPane pillsPane = new FlowPane();
        pillsPane.setHgap(10);
        pillsPane.setVgap(8);

        for (RoadmapMilestone m : mastered) {
            Label pill = new Label(String.format("✓ %s (Score: %.0f%% / Target: %.0f%%)",
                    m.getSkill(), m.getDemonstratedScore(), m.getTargetScore()));
            pill.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32; -fx-padding: 4px 10px; -fx-background-radius: 12px; -fx-font-size: 11.5px; -fx-font-weight: bold;");
            pillsPane.getChildren().add(pill);
        }

        box.getChildren().addAll(titleRow, desc, pillsPane);
        masteredExemptContainer.getChildren().add(box);
    }

    private void renderCourseRecommendations(PersonalizedRoadmap roadmap) {
        coursesContainer.getChildren().clear();

        ActiveWeekInfo active = findActiveWeek(roadmap);
        String activeSkill = (active != null) ? active.milestone.getSkill() : null;
        Map<String, Double> scores = (AppState.getInstance().getLatestQuizResult() != null)
                ? AppState.getInstance().getLatestQuizResult().getSkillProfile().getSkillScores()
                : Collections.emptyMap();

        List<CourseRecommendation> courses = recommendationService.getRecommendedCourses(
                roadmap.getCareerTrack(), scores, activeSkill, roadmap
        );

        if (courses.isEmpty()) {
            Label emptyLbl = new Label("No external course recommendations found for this career track.");
            emptyLbl.getStyleClass().add("legend-item");
            coursesContainer.getChildren().add(emptyLbl);
            return;
        }

        // Limit to top 5 recommendations
        int count = Math.min(5, courses.size());
        for (int i = 0; i < count; i++) {
            CourseRecommendation c = courses.get(i);
            VBox card = new VBox(6);
            card.getStyleClass().add("recommendation-card");

            HBox row1 = new HBox(10);
            row1.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label(c.getCourseName());
            title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1D1E3A;");
            HBox.setHgrow(title, Priority.ALWAYS);

            Label provBadge = new Label(c.getProvider());
            provBadge.getStyleClass().add("badge-provider");

            Label lvlBadge = new Label(c.getLevel());
            String lvlLower = c.getLevel().toLowerCase();
            if (lvlLower.contains("begin") || lvlLower.contains("found")) {
                lvlBadge.getStyleClass().add("badge-level-beginner");
            } else if (lvlLower.contains("inter")) {
                lvlBadge.getStyleClass().add("badge-level-intermediate");
            } else {
                lvlBadge.getStyleClass().add("badge-level-advanced");
            }

            row1.getChildren().addAll(title, provBadge, lvlBadge);

            Label skillLbl = new Label("Skill Focus: " + c.getSkill());
            skillLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #2B2A6B; -fx-font-weight: 600;");

            Label desc = new Label(c.getDescription());
            desc.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #4B5563;");
            desc.setWrapText(true);

            HBox btmRow = new HBox();
            btmRow.setAlignment(Pos.CENTER_RIGHT);
            Button openBtn = new Button("View Course Details ↗");
            openBtn.getStyleClass().add("btn-open-link");
            openBtn.setOnAction(e -> openUrl(c.getOfficialUrl()));
            btmRow.getChildren().add(openBtn);

            card.getChildren().addAll(row1, skillLbl, desc, btmRow);
            coursesContainer.getChildren().add(card);
        }
    }

    private void renderCertificationRecommendations(PersonalizedRoadmap roadmap) {
        certificationsContainer.getChildren().clear();

        ActiveWeekInfo active = findActiveWeek(roadmap);
        String activeSkill = (active != null) ? active.milestone.getSkill() : null;
        Map<String, Double> scores = (AppState.getInstance().getLatestQuizResult() != null)
                ? AppState.getInstance().getLatestQuizResult().getSkillProfile().getSkillScores()
                : Collections.emptyMap();

        List<CertificationRecommendation> certs = recommendationService.getRecommendedCertifications(
                roadmap.getCareerTrack(), scores, activeSkill, roadmap
        );

        if (certs.isEmpty()) {
            Label emptyLbl = new Label("No industry certification mappings found for this career track.");
            emptyLbl.getStyleClass().add("legend-item");
            certificationsContainer.getChildren().add(emptyLbl);
            return;
        }

        int count = Math.min(4, certs.size());
        for (int i = 0; i < count; i++) {
            CertificationRecommendation cert = certs.get(i);
            VBox card = new VBox(6);
            card.getStyleClass().add("recommendation-card");

            HBox row1 = new HBox(10);
            row1.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label(cert.getCertificationName());
            title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1D1E3A;");
            HBox.setHgrow(title, Priority.ALWAYS);

            Label provBadge = new Label(cert.getProvider());
            provBadge.getStyleClass().add("badge-provider");

            Label lvlBadge = new Label(cert.getLevel() + " Level");
            String lvlLower = cert.getLevel().toLowerCase();
            if (lvlLower.contains("entry")) {
                lvlBadge.getStyleClass().add("badge-level-beginner");
            } else if (lvlLower.contains("assoc")) {
                lvlBadge.getStyleClass().add("badge-level-intermediate");
            } else {
                lvlBadge.getStyleClass().add("badge-level-advanced");
            }

            row1.getChildren().addAll(title, provBadge, lvlBadge);

            Label skillLbl = new Label("Certified Domain: " + cert.getSkill());
            skillLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #2B2A6B; -fx-font-weight: 600;");

            Label desc = new Label(cert.getDescription());
            desc.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #4B5563;");
            desc.setWrapText(true);

            HBox btmRow = new HBox();
            btmRow.setAlignment(Pos.CENTER_RIGHT);
            Button openBtn = new Button("Official Credential Info ↗");
            openBtn.getStyleClass().add("btn-open-link");
            openBtn.setOnAction(e -> openUrl(cert.getOfficialUrl()));
            btmRow.getChildren().add(openBtn);

            card.getChildren().addAll(row1, skillLbl, desc, btmRow);
            certificationsContainer.getChildren().add(card);
        }
    }

    private void openUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ignored) {
            // Graceful fallback in environments without browser access
        }
    }

    /**
     * Opens an interactive 5-question weekly learning assessment dialog.
     * Grades immediately on submission.
     * Pass: >= 80% (at least 4 of 5 correct).
     * Needs Review: < 80%.
     */
    private void openWeeklyAssessmentDialog(String careerTrack, String skill, int weekInMilestone, int overallWeekNum) {
        WeeklyAssessment assessment = weeklyAssessmentEngine.startAssessment(careerTrack, skill, weekInMilestone);

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Weekly Learning Assessment");
        dialog.setHeaderText(null);

        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/com/careercompass/styles/style.css").toExternalForm());
        pane.getButtonTypes().add(ButtonType.CLOSE);
        pane.lookupButton(ButtonType.CLOSE).setVisible(false);

        VBox contentBox = new VBox(16);
        contentBox.setPadding(new Insets(20));
        contentBox.setPrefWidth(680);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("⚡");
        icon.setStyle("-fx-font-size: 20px;");
        VBox titleCol = new VBox(2);
        Label titleLbl = new Label("Week " + overallWeekNum + " Assessment: " + skill);
        titleLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2B2A6B;");
        Label subLbl = new Label("Answer all 5 questions to verify your learning. Passing benchmark: 80% (4 of 5 correct).");
        subLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #606484;");
        titleCol.getChildren().addAll(titleLbl, subLbl);
        header.getChildren().addAll(icon, titleCol);

        contentBox.getChildren().add(header);

        // Questions Container
        VBox questionsContainer = new VBox(16);
        Map<String, ToggleGroup> toggleGroupMap = new HashMap<>();

        int qIndex = 1;
        for (WeeklyAssessmentQuestion q : assessment.getQuestions()) {
            VBox qBox = new VBox(8);
            qBox.setStyle("-fx-background-color: #FAFBFD; -fx-background-radius: 8px; -fx-padding: 12px 16px; -fx-border-color: #E2E3F0; -fx-border-radius: 8px;");

            Label qLbl = new Label("Question " + qIndex + " of 5: " + q.getQuestion());
            qLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1D1E3A;");
            qLbl.setWrapText(true);

            ToggleGroup group = new ToggleGroup();
            toggleGroupMap.put(q.getAssessmentId(), group);

            VBox optionsCol = new VBox(6);
            optionsCol.setPadding(new Insets(4, 0, 4, 10));

            RadioButton rbA = createAssessmentRadioButton("A)", q.getOptionA(), "A", group);
            RadioButton rbB = createAssessmentRadioButton("B)", q.getOptionB(), "B", group);
            RadioButton rbC = createAssessmentRadioButton("C)", q.getOptionC(), "C", group);
            RadioButton rbD = createAssessmentRadioButton("D)", q.getOptionD(), "D", group);

            optionsCol.getChildren().addAll(rbA, rbB, rbC, rbD);
            qBox.getChildren().addAll(qLbl, optionsCol);
            questionsContainer.getChildren().add(qBox);
            qIndex++;
        }

        ScrollPane scroll = new ScrollPane(questionsContainer);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(400);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        contentBox.getChildren().add(scroll);

        // Submit action row
        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Label validationMsg = new Label();
        validationMsg.setStyle("-fx-text-fill: #D84315; -fx-font-size: 11.5px; -fx-font-weight: bold;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> dialog.close());

        Button submitBtn = new Button("Submit Assessment");
        submitBtn.getStyleClass().add("btn-finish");

        actionRow.getChildren().addAll(validationMsg, cancelBtn, submitBtn);
        contentBox.getChildren().add(actionRow);

        submitBtn.setOnAction(e -> {
            Map<String, String> answers = new HashMap<>();
            for (Map.Entry<String, ToggleGroup> entry : toggleGroupMap.entrySet()) {
                Toggle selected = entry.getValue().getSelectedToggle();
                if (selected != null && selected.getUserData() != null) {
                    answers.put(entry.getKey(), selected.getUserData().toString());
                }
            }

            if (answers.size() < assessment.getQuestionCount()) {
                validationMsg.setText("Please answer all " + assessment.getQuestionCount() + " questions before submitting (" + answers.size() + "/" + assessment.getQuestionCount() + " answered).");
                return;
            }

            WeeklyAssessmentResult result = weeklyAssessmentEngine.gradeAssessment(assessment, answers);
            renderAssessmentResultsInDialog(dialog, contentBox, result, careerTrack, skill, weekInMilestone, overallWeekNum);
        });

        pane.setContent(contentBox);
        dialog.showAndWait();
    }

    private void renderAssessmentResultsInDialog(Dialog<Void> dialog, VBox contentBox,
                                                 WeeklyAssessmentResult result,
                                                 String careerTrack, String skill,
                                                 int weekInMilestone, int overallWeekNum) {
        contentBox.getChildren().clear();

        // Header status box
        VBox statusBox = new VBox(6);
        statusBox.setAlignment(Pos.CENTER);
        statusBox.setPadding(new Insets(16));
        statusBox.setStyle(result.isPassed()
                ? "-fx-background-color: #ECFDF5; -fx-border-color: #6EE7B7; -fx-border-radius: 8px; -fx-background-radius: 8px;"
                : "-fx-background-color: #FFFBEB; -fx-border-color: #FCD34D; -fx-border-radius: 8px; -fx-background-radius: 8px;"
        );

        Label statusIcon = new Label(result.isPassed() ? "🎉 PASSED!" : "⚠️ NEEDS REVIEW");
        statusIcon.setStyle(result.isPassed()
                ? "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #065F46;"
                : "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #92400E;"
        );

        Label scoreLbl = new Label(String.format("Demonstrated Score: %d / %d (%.0f%%) • Passing Benchmark: 80%%",
                result.getCorrectCount(), result.getTotalQuestions(), result.getScorePercentage()));
        scoreLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #1D1E3A;");

        Label adviceLbl = new Label(result.isPassed()
                ? "Congratulations! You have verified your comprehension of Week " + overallWeekNum + " coursework. Subsequent milestones are unlocked."
                : "You scored below the 80% passing threshold. Please review the detailed explanations below and retake the assessment."
        );
        adviceLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4B5563;");
        adviceLbl.setWrapText(true);

        statusBox.getChildren().addAll(statusIcon, scoreLbl, adviceLbl);
        contentBox.getChildren().add(statusBox);

        // Detailed question review list
        VBox reviewList = new VBox(12);
        int idx = 1;
        for (WeeklyAssessmentResult.QuestionReview rev : result.getReviews()) {
            VBox qCard = new VBox(6);
            qCard.setStyle("-fx-background-color: #FAFBFD; -fx-border-color: " + (rev.isCorrect() ? "#A7F3D0" : "#FECACA")
                    + "; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 12px 14px;");

            HBox qTitleRow = new HBox(8);
            qTitleRow.setAlignment(Pos.CENTER_LEFT);
            Label checkIcon = new Label(rev.isCorrect() ? "✓ Correct" : "✗ Incorrect");
            checkIcon.setStyle(rev.isCorrect()
                    ? "-fx-text-fill: #059669; -fx-font-weight: bold; -fx-font-size: 11.5px;"
                    : "-fx-text-fill: #DC2626; -fx-font-weight: bold; -fx-font-size: 11.5px;");

            Label qTitle = new Label("Question " + idx + ": " + rev.getQuestion().getQuestion());
            qTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #1D1E3A;");
            qTitle.setWrapText(true);
            HBox.setHgrow(qTitle, Priority.ALWAYS);

            qTitleRow.getChildren().addAll(qTitle, checkIcon);

            Label ansLine = new Label(String.format("Your Answer: (%s) %s",
                    rev.getSelectedOption() != null ? rev.getSelectedOption() : "None",
                    rev.getSelectedText()));
            ansLine.setStyle("-fx-font-size: 11.5px; -fx-text-fill: " + (rev.isCorrect() ? "#065F46;" : "#991B1B;"));

            VBox extraBox = new VBox(4);
            if (!rev.isCorrect()) {
                Label correctLine = new Label(String.format("Correct Answer: (%s) %s",
                        rev.getQuestion().getCorrectOption(), rev.getCorrectText()));
                correctLine.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #065F46;");
                extraBox.getChildren().add(correctLine);
            }

            Label expl = new Label("Explanation: " + rev.getExplanation());
            expl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #4B5563; -fx-font-style: italic;");
            expl.setWrapText(true);
            extraBox.getChildren().add(expl);

            qCard.getChildren().addAll(qTitleRow, ansLine, extraBox);
            reviewList.getChildren().add(qCard);
            idx++;
        }

        ScrollPane scrollReview = new ScrollPane(reviewList);
        scrollReview.setFitToWidth(true);
        scrollReview.setPrefHeight(380);
        scrollReview.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        contentBox.getChildren().add(scrollReview);

        // Action Buttons
        HBox bottomRow = new HBox(12);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);

        if (!result.isPassed()) {
            Button retakeBtn = new Button("↺ Retake Assessment");
            retakeBtn.getStyleClass().add("btn-primary");
            retakeBtn.setOnAction(e -> {
                dialog.close();
                openWeeklyAssessmentDialog(careerTrack, skill, weekInMilestone, overallWeekNum);
            });
            bottomRow.getChildren().add(retakeBtn);
        }

        Button doneBtn = new Button("Done / Return to Roadmap");
        doneBtn.getStyleClass().add("btn-secondary");
        doneBtn.setOnAction(e -> {
            dialog.close();
            // Re-render roadmap with updated progress
            initialize();
        });
        bottomRow.getChildren().add(doneBtn);

        contentBox.getChildren().add(bottomRow);
    }

    private RadioButton createAssessmentRadioButton(String prefix, String optionText, String value, ToggleGroup group) {
        RadioButton rb = new RadioButton(prefix + "  " + (optionText != null ? optionText : ""));
        rb.setToggleGroup(group);
        rb.setUserData(value);
        rb.setWrapText(true);
        rb.setMaxWidth(Double.MAX_VALUE);
        rb.getStyleClass().add("assessment-radio-option");
        return rb;
    }

    @FXML
    private void handleBack() {
        SceneManager.showCareerFitScreen();
    }

    @FXML
    private void handleRetakeQuiz() {
        String career = AppState.getInstance().getCurrentStudent() != null
                ? AppState.getInstance().getCurrentStudent().getTargetCareer()
                : "Cybersecurity";
        AppState.getInstance().startNewQuiz(career);
        SceneManager.showQuizScreen();
    }

    @FXML
    private void handleNewProfile() {
        SceneManager.showProfileScreen();
    }
}
