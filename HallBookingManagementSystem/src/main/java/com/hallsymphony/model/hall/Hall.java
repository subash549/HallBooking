package com.hallsymphony.model.hall;

public abstract class Hall {
    protected String hallId;
    protected String hallName;
    protected String hallType;
    protected int capacity;
    protected double ratePerHour;
    protected String status; // AVAILABLE, MAINTENANCE, BOOKED

    public Hall(String hallId, String hallName, String hallType, int capacity, double ratePerHour, String status) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.hallType = hallType;
        this.capacity = capacity;
        this.ratePerHour = ratePerHour;
        this.status = status;
    }

    public abstract String getHallCategory();

    public double calculateCost(int hours) {
        return ratePerHour * hours;
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
    }

    public String getHallDetails() {
        return String.format("Hall: %s (%s) - Capacity: %d, Rate: RM%.2f/hr, Status: %s",
                hallName, hallType, capacity, ratePerHour, status);
    }

    // Getters and Setters
    public String getHallId() { return hallId; }
    public void setHallId(String hallId) { this.hallId = hallId; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getHallType() { return hallType; }
    public void setHallType(String hallType) { this.hallType = hallType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getRatePerHour() { return ratePerHour; }
    public void setRatePerHour(double ratePerHour) { this.ratePerHour = ratePerHour; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return hallId + ";" + hallName + ";" + hallType + ";" + capacity + ";" + ratePerHour + ";" + status;
    }
}