package com.speedcalc.ai.models;

/**
 * AI-generated weekly performance report (mirrors Firestore `ai_reports`).
 */
public class AiReport {
    private String uid;
    private String reportText;
    private String focusTopic;
    private String strongTopic;
    private double accuracy;
    private double averageTime;
    private long createdAt;

    public AiReport() {}

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getReportText() { return reportText; }
    public void setReportText(String reportText) { this.reportText = reportText; }

    public String getFocusTopic() { return focusTopic; }
    public void setFocusTopic(String focusTopic) { this.focusTopic = focusTopic; }

    public String getStrongTopic() { return strongTopic; }
    public void setStrongTopic(String strongTopic) { this.strongTopic = strongTopic; }

    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

    public double getAverageTime() { return averageTime; }
    public void setAverageTime(double averageTime) { this.averageTime = averageTime; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
