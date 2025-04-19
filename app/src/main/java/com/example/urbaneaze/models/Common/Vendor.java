package com.example.urbaneaze.models.Common;

public class Vendor {
    public String name, phone, occupation;

    public Vendor() {} // Needed for Firebase

    public Vendor(String name, String phone, String occupation) {
        this.name = name;
        this.phone = phone;
        this.occupation = occupation;
    }
}
