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
    private String selectedDate;
    private String selectedTime;
    private List<String> selectedAmenities;

    public FacilityBooking() {
        // Required empty constructor for Firebase
    }

    // Constructor
    public FacilityBooking(String userName, String selectedDate, String selectedTime, List<String> selectedAmenities) {
        this.userName = userName;
        this.selectedDate = selectedDate;
        this.selectedTime = selectedTime;
        this.selectedAmenities = selectedAmenities;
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

    // Setters
    public void setId(String id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setDate(String date) { this.date = date; }
    // Getter for selectedDate
    public String getSelectedDate() {
        return selectedDate;
    }

    // Getter for selectedTime
    public String getSelectedTime() {
        return selectedTime;
    }

    // Getter for selectedAmenities
    public List<String> getSelectedAmenities() {
        return selectedAmenities;
    }
    public void setStartTime(int startTime) { this.startTime = startTime; }
    public void setEndTime(int endTime) { this.endTime = endTime; }
    public void setAmenity(String amenity) { this.amenity = amenity; }
    public void setSocietyCode(String societyCode) { this.societyCode = societyCode; }
}
