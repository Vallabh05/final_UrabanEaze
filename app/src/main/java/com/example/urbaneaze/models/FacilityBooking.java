

package com.example.urbaneaze.models;

public class FacilityBooking {
    private String facilityName;
    private String userName;
    private String date;
    private String time;

    // Default constructor (required for Firebase)
    public FacilityBooking() {}

    // Constructor
    public FacilityBooking(String facilityName, String userName, String date, String time) {
        this.facilityName = facilityName;
        this.userName = userName;
        this.date = date;
        this.time = time;
    }

    // Getters
    public String getFacilityName() {
        return facilityName;
    }

    public String getUserName() {
        return userName;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }
}
