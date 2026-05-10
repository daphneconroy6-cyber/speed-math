package com.speedcalc.ai.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AttemptQuestionDao {

    @Insert
    void insertAll(List<AttemptQuestion> questions);

    @Insert
    long insert(AttemptQuestion question);

    @Query("SELECT * FROM attempt_questions WHERE attemptId = :attemptId")
    List<AttemptQuestion> getForAttempt(int attemptId);

    @Query("SELECT * FROM attempt_questions WHERE status = :status ORDER BY id DESC LIMIT :limit")
    List<AttemptQuestion> getByStatus(String status, int limit);

    @Query("SELECT * FROM attempt_questions ORDER BY id DESC LIMIT :limit")
    List<AttemptQuestion> getRecent(int limit);

    @Query("SELECT * FROM attempt_questions")
    List<AttemptQuestion> getAll();

    @Query("DELETE FROM attempt_questions")
    void clear();
}
