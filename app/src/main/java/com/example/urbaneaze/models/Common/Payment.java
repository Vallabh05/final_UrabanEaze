package com.example.urbaneaze.models.Common;

public class Payment {
    private String amount;
    private String type;
    private String timestamp;

    public Payment() {
    }

    public Payment(String amount, String type, String date) {
        this.amount = amount;
        this.type = type;
        this.timestamp = date;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTimestamp() {
        return timestamp; // Firebase needs this
    }

    public void setTimestamp(String timestamp) { // Firebase needs this
        this.timestamp = timestamp;
    }
}
