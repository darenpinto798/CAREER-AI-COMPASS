# CareerCompass AI — Objective Skill Assessment & Career Fit Platform

A modern JavaFX desktop application for **CareerCompass AI**, featuring objective multiple-choice question assessments, verified skill profiling, and cross-career fit rankings across 8 standardized industry tracks based on real competency datasets.

---

## 🎨 Color Scheme & Design
- **Primary Navy:** `#2B2A6B`
- **Background & Light Lavender:** `#EEEFF7` / `#F5F6FC`
- **Highlight Accents:** 
  - Skill Gaps / Needs Improvement: `#D84315` / `#C62828` (Orange/Red)
  - Targets Met / Strong Competency: `#2E7D32` (Green)
  - Developing Competency: `#E65100` / `#283593` (Amber/Navy)
- **Top Navigation Bar:** Persistent stepper header showing active, completed, and upcoming screens (`1. Profile → 2. Objective Quiz → 3. Results & Skills → 4. Career Fit & Ranking`).

---

## 🧭 Objective Assessment Flow

```
Student Profile / Basic Details & Career Selection
                      ↓
       Career-Specific Objective Quiz (20 MCQs)
                      ↓
       Quiz Results & Demonstrated Skill Profile
                      ↓
   Career Fit Analysis & Cross-Career Ranking (All 8 Tracks)
```

1. **Student Profile & Career Selection (`profile-view.fxml`)**
   - Collects Candidate Name, Current Education Level, Target Career Track, and Target Graduation Year.
   - Sourced from the **8 standardized career tracks**:
     1. Cybersecurity
     2. AI / Machine Learning
     3. AI Security
     4. Quantum Computing
     5. Software Engineering
     6. Data Science
     7. Cloud / DevOps
     8. Web Development

2. **Career-Specific Objective Quiz (`quiz-view.fxml`)**
   - 20 balanced questions selected from a 25-question pool per career using blueprint skill quotas.
   - Question pool and 4 answer choices randomized per attempt using `SecureRandom`.
   - Option preservation by question ID — navigating backward (`← Previous`) restores previously highlighted answers without data loss.
   - Strict validation: user must answer current question to advance, and all 20 questions must be answered to finish.

3. **Quiz Results & Skill Profile (`quiz-results-view.fxml`)**
   - Displays Selected Interest, Overall Performance % (and correct/20 count), and Performance Tier badge.
   - Skill-by-skill competency breakdown:
     - **Strong:** 80% – 100%
     - **Developing:** 60% – 79%
     - **Needs Improvement:** Below 60%
   - Grounded objective disclaimer: insight into demonstrated competency without overclaiming hiring guarantees.

4. **Career Fit Analysis & Cross-Career Ranking (`career-fit-view.fxml`)**
   - Calculates demonstrated fit: $\sum (\text{skill score} \times \text{weight})$ using `career_skill_weights.csv`.
   - Compares the demonstrated `SkillProfile` across **all 8 career tracks**, ranked from #1 to #8.
   - Explicitly handles unassessed skills from other career domains as 0% unverified proficiency (never assumed 100%), with transparent skill coverage indicators (e.g. *6 of 6 skills assessed* vs *3 of 8 skills assessed*).

---

## 📂 Project Architecture

```
CareerCompassAI/
├── pom.xml
├── mvnw.cmd
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/careercompass/
    │   │       ├── Main.java                        (Application entry point)
    │   │       ├── ui/
    │   │       │   └── SceneManager.java            (Stage & screen switching manager)
    │   │       ├── model/
    │   │       │   ├── Student.java                 (Student profile POJO)
    │   │       │   ├── Question.java                (Objective question from CSV)
    │   │       │   ├── AnswerOption.java            (Shuffled answer choice with correctness state)
    │   │       │   ├── QuizQuestion.java            (Active quiz question with shuffled options)
    │   │       │   ├── SkillResult.java             (Skill breakdown with classification)
    │   │       │   ├── SkillProfile.java            (Demonstrated skill profile)
    │   │       │   ├── CareerFit.java               (Career fit score & coverage model)
    │   │       │   ├── QuizResult.java              (Aggregated assessment results)
    │   │       │   └── AppState.java                (Shared in-memory state repository)
    │   │       ├── data/
    │   │       │   ├── CsvParser.java               (RFC 4180 CSV parser for quoted fields)
    │   │       │   ├── QuestionBankRepository.java  (Loads & validates question_bank.csv)
    │   │       │   ├── QuizBlueprintRepository.java (Loads & validates quiz_blueprint.csv)
    │   │       │   ├── CareerWeightsRepository.java (Loads & validates career_skill_weights.csv)
    │   │       │   ├── QuizGenerator.java           (Balanced 20-question selection & randomization)
    │   │       │   ├── QuizEngine.java              (Quiz state, answer tracking & evaluation)
    │   │       │   └── CareerFitCalculator.java     (Cross-career weighted fit calculation)
    │   │       └── controller/
    │   │           ├── ProfileController.java       (Screen 1: Profile & Career Selection)
    │   │           ├── QuizController.java          (Screen 2: Objective Quiz)
    │   │           ├── QuizResultsController.java   (Screen 3: Quiz Results & Skill Profile)
    │   │           └── CareerFitController.java     (Screen 4: Career Fit & Cross-Career Ranking)
    │   └── resources/
    │       ├── data/
    │       │   ├── question_bank.csv                (200 MCQs across 8 tracks)
    │       │   ├── quiz_blueprint.csv               (20-question quotas per skill)
    │       │   └── career_skill_weights.csv         (Skill weights summing to 1.0 per track)
    │       ├── styles/
    │       │   └── style.css                        (Centralized modern stylesheet)
    │       └── view/
    │           ├── profile-view.fxml
    │           ├── quiz-view.fxml
    │           ├── quiz-results-view.fxml
    │           └── career-fit-view.fxml
    └── test/
        └── java/com/careercompass/data/
            ├── DataRepositoryTest.java              (Validates 200 questions, blueprints, weights)
            ├── QuizGeneratorAndEngineTest.java      (20-Q balance, randomization, navigation, scoring)
            └── ErrorHandlingAndEdgeCaseTest.java    (Parser edge cases, error handling, classifications)
```

---

## 🚀 How to Run and Test

### Run Unit Test Suite
```powershell
mvn test
```

### Run the Application GUI
```powershell
mvn javafx:run
```
*(Or use `.\mvnw.cmd javafx:run`)*
