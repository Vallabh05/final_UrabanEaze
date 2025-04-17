package com.example.urbaneaze.models.Common;

public class TimeSlot {
    private int startHour;
    private int endHour;
    private boolean isBooked;

    public TimeSlot(int startHour, int endHour, boolean isBooked) {
        this.startHour = startHour;
        this.endHour = endHour;
        this.isBooked = isBooked;
    }

    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
    public boolean isBooked() { return isBooked; }
}
