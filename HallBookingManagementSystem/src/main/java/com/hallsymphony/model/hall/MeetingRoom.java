package com.hallsymphony.model.hall;

public class MeetingRoom extends Hall {

    public MeetingRoom(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, "MEETING", capacity, ratePerHour, status);
    }

    @Override
    public String getHallCategory() {
        return "MEETING";
    }

    // Meeting room specific features
    public boolean hasProjector() {
        return true;
    }

    public boolean hasWhiteboard() {
        return true;
    }
}