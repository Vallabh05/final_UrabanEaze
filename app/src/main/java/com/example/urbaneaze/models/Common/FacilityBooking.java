package com.example.urbaneaze.models.Common;

import java.util.List;

public class FacilityBooking {
    private String id;
    private String userId;
    private String userName;
    private String date;
    private int startTime;
    private int endTime;
    private String amenity;
    private String societyCode;
    private String flatNumber;

    // Optional fields (not actively used in booking flow but kept for future flexibility)
    private String selectedDate;
    private String selectedTime;
    private List<String> selectedAmenities;

    // Required no-arg constructor for Firebase
    public FacilityBooking() {}

    // Full constructor used in booking creation
    public FacilityBooking(String userId, String userName, String amenity, String date,
                           int startTime, int endTime, String societyCode, String flatNumber) {
        this.userId = userId;
        this.userName = userName;
        this.amenity = amenity;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.societyCode = societyCode;
        this.flatNumber = flatNumber;
        this.id = java.util.UUID.randomUUID().toString(); // Generate unique ID
    }

    // Getters
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getDate() { return date; }
    public int getStartTime() { return startTime; }
    public int getEndTime() { return endTime; }
    public String getAmenity() { return amenity; }
    public String getSocietyCode() { return societyCode; }
    public String getFlatNumber() { return flatNumber; }

    public String getSelectedDate() { return selectedDate; }
    public String getSelectedTime() { return selectedTime; }
    public List<String> getSelectedAmenities() { return selectedAmenities; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setDate(String date) { this.date = date; }
    public void setStartTime(int startTime) { this.startTime = startTime; }
    public void setEndTime(int endTime) { this.endTime = endTime; }
    public void setAmenity(String amenity) { this.amenity = amenity; }
    public void setSocietyCode(String societyCode) { this.societyCode = societyCode; }
    public void setFlatNumber(String flatNumber) { this.flatNumber = flatNumber; }

    public void setSelectedDate(String selectedDate) { this.selectedDate = selectedDate; }
    public void setSelectedTime(String selectedTime) { this.selectedTime = selectedTime; }
    public void setSelectedAmenities(List<String> selectedAmenities) { this.selectedAmenities = selectedAmenities; }
}
