package com.example.urbaneaze.models.Common;

public class Payment {
    private String amount;
    private String type;
    private String date;

    public Payment() {
    }

    public Payment(String amount, String type, String date) {
        this.amount = amount;
        this.type = type;
        this.date = date;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
