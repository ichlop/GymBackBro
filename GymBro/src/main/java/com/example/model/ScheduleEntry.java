package com.example.model;

import java.util.List;

public class ScheduleEntry {

    private String time; // π.χ. 08:00
    private List<String> days; // λίστα τιμών για κάθε μέρα

    // Getters + Setters
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public List<String> getDays() { return days; }
    public void setDays(List<String> days) { this.days = days; }
}

