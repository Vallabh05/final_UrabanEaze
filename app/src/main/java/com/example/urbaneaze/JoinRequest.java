package com.example.urbaneaze;

public class JoinRequest {
    private String requestId;
    private String userId;
    private String societyId;
    private String status;
    private String userName;  // ✅ Field for storing username
    private String role;      // ✅ New field for storing role

    public JoinRequest() {}

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSocietyId() {
        return societyId;
    }

    public void setSocietyId(String societyId) {
        this.societyId = societyId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserName() {
        return userName != null ? userName : "Unknown";  // ✅ Prevents null values
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRole() {
        return role != null ? role : "Unknown";  // ✅ Prevents null values
    }

    public void setRole(String role) {
        this.role = role;
    }
}
