package com.speedcalc.ai.utils;

/**
 * Central place for string/int constants used across the app.
 */
public final class Constants {

    private Constants() {}

    // SharedPreferences
    public static final String PREFS_NAME = "speedcalc_prefs";
    public static final String PREF_USER_UID = "user_uid";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_POINTS = "user_points";
    public static final String PREF_LAST_QUIZ_DATE = "last_quiz_date";
    public static final String PREF_CURRENT_STREAK = "current_streak";
    public static final String PREF_BEST_STREAK = "best_streak";

    // Question types
    public static final String TYPE_DIRECT_INPUT = "DIRECT_INPUT";
    public static final String TYPE_MULTIPLE_CHOICE = "MULTIPLE_CHOICE";

    // Question modes
    public static final String MODE_NUMBER_RANGE = "NUMBER_RANGE";
    public static final String MODE_RANDOM = "RANDOM";

    // Difficulty
    public static final String DIFF_EASY = "Easy";
    public static final String DIFF_MEDIUM = "Medium";
    public static final String DIFF_HARD = "Hard";

    // Answer status
    public static final String STATUS_CORRECT = "CORRECT";
    public static final String STATUS_WRONG = "WRONG";
    public static final String STATUS_SKIPPED = "SKIPPED";

    // Module names (match QuestionGenerator factory)
    public static final String MODULE_ADDITION = "Addition";
    public static final String MODULE_SUBTRACTION = "Subtraction";
    public static final String MODULE_MULTIPLICATION = "Multiplication";
    public static final String MODULE_DIVISION = "Division";
    public static final String MODULE_SIMPLIFICATION = "Simplification";
    public static final String MODULE_QUADRATIC = "Quadratic";
    public static final String MODULE_COMPLEXITY = "Complexity";
    public static final String MODULE_WORKOUT = "Workout";

    // Session modes (for Attempt entity)
    public static final String SESSION_PRACTICE = "PRACTICE";
    public static final String SESSION_QUIZ = "QUIZ";
    public static final String SESSION_WORKOUT = "WORKOUT";
    public static final String SESSION_ERROR_PRACTICE = "ERROR_PRACTICE";

    // Scoring
    public static final double POINTS_CORRECT = 2.0;
    public static final double POINTS_WRONG = -0.5;
    public static final double POINTS_SKIPPED = 0.0;

    // Auto-submit timeout in MCQ mode (ms)
    public static final long AUTO_SUBMIT_DELAY_MS = 1200L;

    // Grok backend proxy endpoint. Update with your deployed URL.
    public static final String GROK_BACKEND_URL =
            "https://example.com/api/grok-report";
}
