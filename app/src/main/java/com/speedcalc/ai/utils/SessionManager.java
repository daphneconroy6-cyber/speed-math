package com.speedcalc.ai.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.speedcalc.ai.models.User;

import java.util.UUID;

/**
 * Lightweight local auth / profile persistence backed by SharedPreferences.
 * Acts as a stand-in until Firebase Auth is wired up.
 */
public class SessionManager {

    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        this.prefs = ctx.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return prefs.getString(Constants.PREF_USER_UID, null) != null;
    }

    public void login(String name, String email) {
        String uid = prefs.getString(Constants.PREF_USER_UID, null);
        if (uid == null) uid = "local-" + UUID.randomUUID();
        prefs.edit()
                .putString(Constants.PREF_USER_UID, uid)
                .putString(Constants.PREF_USER_NAME, name)
                .putString(Constants.PREF_USER_EMAIL, email)
                .apply();
    }

    public void logout() {
        prefs.edit()
                .remove(Constants.PREF_USER_UID)
                .remove(Constants.PREF_USER_NAME)
                .remove(Constants.PREF_USER_EMAIL)
                .apply();
    }

    public User currentUser() {
        String uid = prefs.getString(Constants.PREF_USER_UID, null);
        if (uid == null) return null;
        User u = new User(
                uid,
                prefs.getString(Constants.PREF_USER_NAME, "Guest"),
                prefs.getString(Constants.PREF_USER_EMAIL, "")
        );
        u.setPoints(prefs.getInt(Constants.PREF_USER_POINTS, 0));
        u.setCurrentStreak(prefs.getInt(Constants.PREF_CURRENT_STREAK, 0));
        u.setBestStreak(prefs.getInt(Constants.PREF_BEST_STREAK, 0));
        return u;
    }

    public void addPoints(int delta) {
        int p = prefs.getInt(Constants.PREF_USER_POINTS, 0) + delta;
        if (p < 0) p = 0;
        prefs.edit().putInt(Constants.PREF_USER_POINTS, p).apply();
    }

    /** Updates the daily practice streak. Call once per completed session. */
    public void bumpStreak() {
        String today = DateUtils.todayKey();
        String last = prefs.getString(Constants.PREF_LAST_QUIZ_DATE, null);
        int current = prefs.getInt(Constants.PREF_CURRENT_STREAK, 0);
        int best = prefs.getInt(Constants.PREF_BEST_STREAK, 0);

        if (today.equals(last)) return; // already counted today

        if (last == null || isYesterday(last)) {
            current += 1;
        } else {
            current = 1; // streak broken
        }
        if (current > best) best = current;

        prefs.edit()
                .putString(Constants.PREF_LAST_QUIZ_DATE, today)
                .putInt(Constants.PREF_CURRENT_STREAK, current)
                .putInt(Constants.PREF_BEST_STREAK, best)
                .apply();
    }

    private boolean isYesterday(String dayKey) {
        return dayKey.equals(DateUtils.dayKey(DateUtils.startOfNDaysAgo(1)));
    }
}
