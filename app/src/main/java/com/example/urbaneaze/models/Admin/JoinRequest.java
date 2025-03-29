package com.example.urbaneaze.models.Admin;

public class JoinRequest {
    private String requestId;
    private String societyId;
    private String status;
    private String userId;
    private String userName;
    private String role;
    private String flatNumber; // Added flatNumber field

    // Default constructor (required for Firebase)
    public JoinRequest() {}

    public JoinRequest(String userId, String societyId, String userName, String role, String flatNumber) {
        this.userId = userId;
        this.societyId = societyId;
        this.userName = userName;
        this.role = role;
        this.flatNumber = flatNumber; // Initialize flatNumber
    }

    // Getters and setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getSocietyCode() { return societyId; }
    public void setSocietyCode(String societyId) { this.societyId = societyId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFlatNumber() { return flatNumber; } // Getter for flatNumber
    public void setFlatNumber(String flatNumber) { this.flatNumber = flatNumber; } // Setter for flatNumber
}
