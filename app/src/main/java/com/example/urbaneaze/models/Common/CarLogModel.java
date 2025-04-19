package com.example.urbaneaze.models.Common;

public class CarLogModel {
    private String rfidTag;
    private String carNumber;
    private String ownerName;
    private String timestamp;

    // Required empty constructor for Firebase
    public CarLogModel() {
    }

    // Getters
    public String getRfidTag() {
        return rfidTag;
    }

    public String getCarNumber() {
        return carNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // Optional: Setters (if you need them)
    public void setRfidTag(String rfidTag) {
        this.rfidTag = rfidTag;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
