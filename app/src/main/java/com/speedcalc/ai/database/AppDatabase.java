package com.speedcalc.ai.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * App-wide Room database singleton.
 * <p>Tables: {@link Attempt}, {@link AttemptQuestion}.
 */
@Database(
        entities = { Attempt.class, AttemptQuestion.class },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "speedcalc.db";
    private static volatile AppDatabase instance;

    public abstract AttemptDao attemptDao();
    public abstract AttemptQuestionDao attemptQuestionDao();

    public static AppDatabase get(Context ctx) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    ctx.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
