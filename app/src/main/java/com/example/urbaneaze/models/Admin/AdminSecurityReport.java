package com.example.urbaneaze.models.Admin;

public class AdminSecurityReport {
    public String reportId;
    public String userId;
    public String description;
    public String timestamp;

    public AdminSecurityReport() { }

    public AdminSecurityReport(String reportId, String userId, String description, String timestamp) {
        this.reportId = reportId;
        this.userId = userId;
        this.description = description;
        this.timestamp = timestamp;
    }
}
