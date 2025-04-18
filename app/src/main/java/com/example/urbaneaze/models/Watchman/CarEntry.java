package com.example.urbaneaze.models.Watchman;

public class CarEntry {
    private String rfidTag;
    private String carNumber;
    private String ownerName;
    private String timestamp;

    public CarEntry() {} // Needed for Firebase

    public CarEntry(String rfidTag, String carNumber, String ownerName, String timestamp) {
        this.rfidTag = rfidTag;
        this.carNumber = carNumber;
        this.ownerName = ownerName;
        this.timestamp = timestamp;
    }

    public String getRfidTag() { return rfidTag; }
    public String getCarNumber() { return carNumber; }
    public String getOwnerName() { return ownerName; }
    public String getTimestamp() { return timestamp; }
}
