package com.speedcalc.ai.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AttemptDao {

    @Insert
    long insert(Attempt attempt);

    @Query("SELECT * FROM attempts ORDER BY createdAt DESC")
    List<Attempt> getAll();

    @Query("SELECT * FROM attempts WHERE attemptId = :id LIMIT 1")
    Attempt getById(int id);

    @Query("SELECT * FROM attempts WHERE moduleName = :module ORDER BY createdAt DESC")
    List<Attempt> getByModule(String module);

    @Query("SELECT * FROM attempts WHERE createdAt >= :fromMillis ORDER BY createdAt DESC")
    List<Attempt> getSince(long fromMillis);

    @Query("SELECT * FROM attempts WHERE createdAt BETWEEN :from AND :to ORDER BY createdAt DESC")
    List<Attempt> getBetween(long from, long to);

    @Query("SELECT COUNT(*) FROM attempts")
    int count();

    @Query("DELETE FROM attempts")
    void clear();
}
