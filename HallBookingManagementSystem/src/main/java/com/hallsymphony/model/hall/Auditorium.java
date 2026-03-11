package com.hallsymphony.model.hall;

public class Auditorium extends Hall {

    public Auditorium(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, "AUDITORIUM", capacity, ratePerHour, status);
    }

    @Override
    public String getHallCategory() {
        return "AUDITORIUM";
    }

    // Auditorium specific features
    public boolean hasStage() {
        return true;
    }

    public boolean hasSoundSystem() {
        return true;
    }
}