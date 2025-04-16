package com.example.urbaneaze.models.Common;

public class CarLogModel {
    private String carNumber;
    private String entryType;
    private String timestamp;

    public CarLogModel() {} // required

    public CarLogModel(String carNumber, String entryType, String timestamp) {
        this.carNumber = carNumber;
        this.entryType = entryType;
        this.timestamp = timestamp;
    }

    public String getCarNumber() { return carNumber; }
    public String getEntryType() { return entryType; }
    public String getTimestamp() { return timestamp; }
}
