package com.example.urbaneaze.models.Common;

import java.util.List;

public class FacilityBooking {
    private List<String> selectedAmenities;
    private String userName;
    private String selectedDate;
    private String selectedTime;

    // Default constructor (required for Firebase)
    public FacilityBooking() {
    }

    // Parameterized constructor
    public FacilityBooking(List<String> selectedAmenities, String userName, String selectedDate, String selectedTime) {
        this.selectedAmenities = selectedAmenities;
        this.userName = userName;
        this.selectedDate = selectedDate;
        this.selectedTime = selectedTime;
    }

    // Getters and Setters
    public List<String> getSelectedAmenities() {
        return selectedAmenities;
    }

    public void setSelectedAmenities(List<String> selectedAmenities) {
        this.selectedAmenities = selectedAmenities;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(String selectedDate) {
        this.selectedDate = selectedDate;
    }

    public String getSelectedTime() {
        return selectedTime;
    }

    public void setSelectedTime(String selectedTime) {
        this.selectedTime = selectedTime;
    }
}