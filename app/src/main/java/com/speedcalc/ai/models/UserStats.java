package com.speedcalc.ai.models;

/**
 * Aggregated dashboard statistics computed from stored attempts.
 */
public class UserStats {
    public int totalQuestions;
    public int totalCorrect;
    public int totalWrong;
    public int totalSkipped;
    public double accuracy;
    public double averageTimeSeconds;
    public int totalAttempts;
    public long totalDurationMillis;

    /** Strongest module name (highest accuracy). May be null. */
    public String strongTopic;
    /** Weakest module name (lowest accuracy). May be null. */
    public String weakTopic;
}
