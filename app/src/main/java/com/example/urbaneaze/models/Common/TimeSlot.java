package com.example.urbaneaze.models.Common;

public class TimeSlot {
    private int startHour;
    private int endHour;
    private boolean isBooked;
    private String userId; // ID of the user who booked the slot

    // Required no-arg constructor for Firebase
    public TimeSlot() {
    }

    // Constructor without userId (used for unbooked slots)
    public TimeSlot(int startHour, int endHour, boolean isBooked) {
        this.startHour = startHour;
        this.endHour = endHour;
        this.isBooked = isBooked;
        this.userId = null;
    }

    // Constructor with userId (used for booked slots)
    public TimeSlot(int startHour, int endHour, boolean isBooked, String userId) {
        this.startHour = startHour;
        this.endHour = endHour;
        this.isBooked = isBooked;
        this.userId = userId;
    }

    // Getters and Setters
    public int getStartHour() {
        return startHour;
    }

    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
