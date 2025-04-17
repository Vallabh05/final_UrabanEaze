package com.example.urbaneaze.models.Members;

public class MemberAnnouncementModel {
    private String text;
    private String fileUrl;
    private String timestamp;

    // Default constructor (needed for Firebase)
    public MemberAnnouncementModel() {}

    // Full constructor
    public MemberAnnouncementModel(String text, String fileUrl, String timestamp) {
        this.text = text;
        this.fileUrl = fileUrl;
        this.timestamp = timestamp;
    }

    // Partial constructor (optional use only)
    public MemberAnnouncementModel(String text, String fileUrl) {
        this.text = text;
        this.fileUrl = fileUrl;
    }

    // Getters
    public String getText() {
        return text;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setText(String text) {
        this.text = text;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
