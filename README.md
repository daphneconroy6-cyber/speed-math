# SpeedCalc AI

**A Java-Based Android Speed Math Training App with AI Performance Analysis**

SpeedCalc AI is a full-featured Android speed math trainer with practice, revision,
quiz, dashboard, history, account, and AI-powered weekly performance analysis.

---

## Features

- **Practice** — dynamic question generation for Addition, Subtraction, Multiplication,
  Division, Simplification, Quadratic, Complexity, and Workout modes.
- **Custom keypad** and **MCQ** answer modes.
- **Auto-submit**, **skip**, **per-question timer**.
- **Result screen** with accuracy, score, duration, and full question review.
- **Attempt History** saved offline via **Room Database**.
- **Dashboard** with summary analytics (chart library ready to be plugged in).
- **Revision** section with formulas, shortcut tricks, and examples.
- **Quiz** section: Daily Quiz, Error Practice, Workout, 1V1 Arena (stub).
- **Account** page with level system, streaks, points.
- **AI Report** screen — hooks a backend that proxies to Grok (never embed the key).
- **Dark theme** with rounded cards and clean typography.

---

## Tech Stack

- Android Studio, **Java**, **XML layouts**
- **Room** (offline attempts, questions, history)
- **Firebase Auth + Firestore** (login, profile, leaderboard, cloud sync) — ready, plug in `google-services.json`
- **MPAndroidChart** (dashboard graphs)
- **Grok API via backend** — the app only talks to your backend, never directly to Grok

### AI request flow

```
Android App  →  Your Backend (Firebase Function / Node)  →  Grok API
                                                         ← response
```

---

## Project Structure

```
app/src/main/java/com/speedcalc/ai/
├── activities/          Splash, Login, Register, Main, Practice, Result,
│                        AttemptHistory, AttemptReview, Settings, AiReport
├── fragments/           Practice, Revision, Quiz, Dashboard, Account
├── models/              User, MathQuestion, ModuleItem, UserStats, AiReport
├── adapters/            Module, QuestionReview, AttemptHistory, Revision
├── generators/          QuestionGenerator interface + Addition, Subtraction,
│                        Multiplication, Division, Simplification, Quadratic,
│                        Workout, Complexity, GeneratorFactory
├── database/            AppDatabase, Attempt, AttemptQuestion, DAOs
└── utils/               Constants, TimerManager, ScoreCalculator,
                         StatsCalculator, DateUtils, SessionManager
```

---

## Getting Started

1. Open the project in Android Studio (Hedgehog+ recommended).
2. Let Gradle sync (uses Gradle 8.4 + AGP 8.1.4).
3. **To enable Firebase:**
   - Create a Firebase project.
   - Add an Android app with package `com.speedcalc.ai`.
   - Download `google-services.json` and place it in `app/`.
   - Uncomment the `google-services` plugin lines in `build.gradle` files.
   - Uncomment Firebase dependencies in `app/build.gradle`.
4. **To enable Grok AI Report:**
   - Deploy a backend (a Firebase Cloud Function or any HTTP endpoint).
   - The backend receives aggregated stats, calls Grok, returns the report text.
   - Update `Constants.GROK_BACKEND_URL` in `utils/Constants.java`.
5. Build and run.

---

## Development Phases

| Phase | Features |
|-------|----------|
| 1 | Splash, Login/Register, Main, Bottom Nav, Practice module grid |
| 2 | Practice setup bottom sheet, PracticeActivity, keypad, timer, skip, auto-submit |
| 3 | Result, question review, attempt save, history |
| 4 | Subtraction, Division, Simplification, Quadratic, Complexity, Workout |
| 5 | Dashboard summary + charts |
| 6 | Revision formulas/tricks, Daily Quiz, Error Practice, Workout |
| 7 | Firebase Auth + Firestore, backend for Grok, AI Report, Leaderboard |

---

## License

MIT — see `LICENSE`.
