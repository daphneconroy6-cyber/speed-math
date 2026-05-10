package com.speedcalc.ai.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Individual question row linked to an {@link Attempt}.
 * Used for the Review screen and Error Practice feature.
 */
@Entity(
        tableName = "attempt_questions",
        foreignKeys = @ForeignKey(
                entity = Attempt.class,
                parentColumns = "attemptId",
                childColumns = "attemptId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = { @Index("attemptId"), @Index("status"), @Index("moduleName") }
)
public class AttemptQuestion {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int attemptId;

    public String moduleName;
    public String questionText;
    public String correctAnswer;
    public String userAnswer;
    public String status;         // CORRECT / WRONG / SKIPPED
    public String questionType;   // DIRECT_INPUT / MULTIPLE_CHOICE
    public String difficulty;

    public long timeTakenMillis;
}
