package com.example.urbaneaze.models.Watchman;

public class SecurityReport {
    private String reportId;
    private String userId;
    private String title;
    private String description;
    private String date;

    // Empty constructor required for Firebase
    public SecurityReport() {
    }

    public SecurityReport(String reportId, String userId, String title, String description, String date) {
        this.reportId = reportId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.date = date;
    }

    public String getReportId() { return reportId; }

    public String getUserId() { return userId; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public String getDate() { return date; }
}
