package com.speedcalc.ai.utils;

/**
 * Pure math helpers for deriving scores and accuracy from a practice session.
 */
public final class ScoreCalculator {

    private ScoreCalculator() {}

    /** @return accuracy percentage (0–100). Returns 0 when no questions. */
    public static double accuracy(int correct, int totalQuestions) {
        if (totalQuestions <= 0) return 0.0;
        return ((double) correct / totalQuestions) * 100.0;
    }

    /** @return weighted score using {@link Constants} point values. */
    public static double score(int correct, int wrong, int skipped) {
        return correct * Constants.POINTS_CORRECT
                + wrong * Constants.POINTS_WRONG
                + skipped * Constants.POINTS_SKIPPED;
    }

    /** @return rounded points awarded to the user for this session. */
    public static int pointsAwarded(double score) {
        return Math.max(0, (int) Math.round(score));
    }

    public static String levelForPoints(int points) {
        if (points >= 5000) return "Master";
        if (points >= 1000) return "Expert";
        if (points >= 500) return "Fast Solver";
        if (points >= 100) return "Learner";
        return "Beginner";
    }
}
