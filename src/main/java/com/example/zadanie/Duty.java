package com.example.zadanie;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class Duty {
    private final StringProperty day;
    private final LocalTime start;
    private final LocalTime end;
    private final StringProperty floor;

    public Duty(String day, LocalTime start, LocalTime end, String floor) {
        this.day = new SimpleStringProperty(day);
        this.start = start;
        this.end = end;
        this.floor = new SimpleStringProperty(floor);
    }

    public StringProperty dayProperty() { return day; }
    public String getDay() { return day.get(); }

    public StringProperty floorProperty() { return floor; }
    public String getFloor() { return floor.get(); }

    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }

    public StringProperty timeProperty() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return new SimpleStringProperty(start.format(fmt) + " - " + end.format(fmt));
    }

    public boolean dayMatches(DayOfWeek today) {
        switch (today) {
            case MONDAY: return getDay().equalsIgnoreCase("Poniedziałek");
            case TUESDAY: return getDay().equalsIgnoreCase("Wtorek");
            case WEDNESDAY: return getDay().equalsIgnoreCase("Środa");
            case THURSDAY: return getDay().equalsIgnoreCase("Czwartek");
            case FRIDAY: return getDay().equalsIgnoreCase("Piątek");
            default: return false;
        }
    }

    public boolean isNow(LocalTime time) {
        return !time.isBefore(start) && !time.isAfter(end);
    }

    public String getTime() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return start.format(fmt) + "-" + end.format(fmt);
    }
}