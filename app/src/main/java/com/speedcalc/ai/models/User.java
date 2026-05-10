package com.speedcalc.ai.models;

/**
 * Local user profile. Mirrors the Firestore `users` document when online.
 */
public class User {
    private String uid;
    private String name;
    private String email;
    private String photoUrl;
    private int points;
    private int currentStreak;
    private int bestStreak;
    private int rank30Days;
    private int lifetimeRank;
    private long createdAt;

    public User() {}

    public User(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.createdAt = System.currentTimeMillis();
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public int getRank30Days() { return rank30Days; }
    public void setRank30Days(int rank30Days) { this.rank30Days = rank30Days; }

    public int getLifetimeRank() { return lifetimeRank; }
    public void setLifetimeRank(int lifetimeRank) { this.lifetimeRank = lifetimeRank; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
