package com.speedcalc.ai.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One row per completed practice / quiz / workout session.
 */
@Entity(tableName = "attempts")
public class Attempt {

    @PrimaryKey(autoGenerate = true)
    public int attemptId;

    public String userId;
    public String moduleName;
    public String mode;          // PRACTICE / QUIZ / WORKOUT / ERROR_PRACTICE
    public String difficulty;

    public int totalQuestions;
    public int correctCount;
    public int wrongCount;
    public int skippedCount;

    public double accuracy;
    public double score;

    public long durationMillis;
    public long createdAt;
}
