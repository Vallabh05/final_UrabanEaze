package com.example.urbaneaze;

public class JoinRequest {
    private String requestId;
    private String userId;
    private String societyId;
    private String status;

    public JoinRequest() {}

    public JoinRequest(String requestId, String userId, String societyId, String status) {
        this.requestId = requestId;
        this.userId = userId;
        this.societyId = societyId;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getSocietyId() { return societyId; }
    public void setSocietyId(String societyId) { this.societyId = societyId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
