package com.example.urbaneaze.models.Common;

public class VisitorRequest {
    private String name;
    private String phone;
    private String purpose;
    private String flat;
    private String customPurposeText;
    private boolean hasCar;
    private String rfidTag;
    private String imageUrl;
    private String status;
    private String watchmanId;
    private String timestamp;
    private String requestId; // <- field

    public VisitorRequest() {
        // Default constructor required for Firebase
    }

    public VisitorRequest(String name, String phone, String purpose, String flat,
                          String customPurposeText, boolean hasCar, String rfidTag,
                          String imageUrl, String status, String watchmanId, String timestamp) {
        this.name = name;
        this.phone = phone;
        this.purpose = purpose;
        this.flat = flat;
        this.customPurposeText = customPurposeText;
        this.hasCar = hasCar;
        this.rfidTag = rfidTag;
        this.imageUrl = imageUrl;
        this.status = status;
        this.watchmanId = watchmanId;
        this.timestamp = timestamp;
    }


    // Getters
    public String getName() {
        return name;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getPhone() {
        return phone;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getFlat() {
        return flat;
    }

    public String getCustomPurposeText() {
        return customPurposeText;
    }

    public boolean isHasCar() {
        return hasCar;
    }

    public String getRfidTag() {
        return rfidTag;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public String getWatchmanId() {
        return watchmanId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public void setFlat(String flat) {
        this.flat = flat;
    }

    public void setCustomPurposeText(String customPurposeText) {
        this.customPurposeText = customPurposeText;
    }

    public void setHasCar(boolean hasCar) {
        this.hasCar = hasCar;
    }

    public void setRfidTag(String rfidTag) {
        this.rfidTag = rfidTag;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setWatchmanId(String watchmanId) {
        this.watchmanId = watchmanId;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
