package com.example.urbaneaze.models.Admin;

public  class Announcement {
    public String text;
    public String fileUrl;
    public String timestamp;

    // Empty constructor for Firebase
    public Announcement() {}

    public Announcement(String text, String fileUrl, String timestamp) {
        this.text = text;
        this.fileUrl = fileUrl;
        this.timestamp = timestamp;
    }
}
