package com.hallsymphony.model.hall;

public class BanquetHall extends Hall {

    public BanquetHall(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, "BANQUET", capacity, ratePerHour, status);
    }

    @Override
    public String getHallCategory() {
        return "BANQUET";
    }

    // Banquet hall specific features
    public boolean hasKitchen() {
        return true;
    }

    public boolean hasDiningTables() {
        return true;
    }
}