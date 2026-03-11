package com.hallsymphony.service;

import com.hallsymphony.model.hall.*;
import com.hallsymphony.util.FileHandler;
import com.hallsymphony.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HallService {

    private static final String HALLS_FILE = "halls.txt";

    public List<Hall> getAllHalls() {
        List<Hall> halls = new ArrayList<>();
        List<String> lines = FileHandler.readFromFile(HALLS_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 6) {
                String hallId = parts[0];
                String hallName = parts[1];
                String hallType = parts[2];
                int capacity = Integer.parseInt(parts[3]);
                double ratePerHour = Double.parseDouble(parts[4]);
                String status = parts[5];

                Hall hall = createHallFromType(hallId, hallName, hallType, capacity, ratePerHour, status);
                if (hall != null) {
                    halls.add(hall);
                }
            }
        }
        return halls;
    }

    private Hall createHallFromType(String hallId, String hallName, String hallType,
                                    int capacity, double ratePerHour, String status) {
        switch (hallType.toUpperCase()) {
            case "AUDITORIUM":
                return new Auditorium(hallId, hallName, capacity, ratePerHour, status);
            case "BANQUET":
                return new BanquetHall(hallId, hallName, capacity, ratePerHour, status);
            case "MEETING":
                return new MeetingRoom(hallId, hallName, capacity, ratePerHour, status);
            default:
                return null;
        }
    }

    public Hall getHallById(String hallId) {
        for (Hall hall : getAllHalls()) {
            if (hall.getHallId().equals(hallId)) {
                return hall;
            }
        }
        return null;
    }

    public List<Hall> getAvailableHalls() {
        return getAllHalls().stream()
                .filter(h -> "AVAILABLE".equals(h.getStatus()))
                .collect(Collectors.toList());
    }

    public boolean addHall(String hallName, String hallType, int capacity, double ratePerHour) {
        String hallId = IdGenerator.generateHallId();
        Hall hall = createHallFromType(hallId, hallName, hallType, capacity, ratePerHour, "AVAILABLE");

        if (hall != null) {
            String hallData = hall.toString();
            return FileHandler.writeToFile(HALLS_FILE, hallData, true);
        }
        return false;
    }

    public boolean updateHall(Hall hall) {
        List<String> lines = FileHandler.readFromFile(HALLS_FILE);
        List<String> updatedLines = new ArrayList<>();
        boolean updated = false;

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 1 && parts[0].equals(hall.getHallId())) {
                updatedLines.add(hall.toString());
                updated = true;
            } else {
                updatedLines.add(line);
            }
        }

        if (updated) {
            return FileHandler.writeToFile(HALLS_FILE, updatedLines, false);
        }
        return false;
    }

    public boolean deleteHall(String hallId) {
        List<String> lines = FileHandler.readFromFile(HALLS_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 1 && !parts[0].equals(hallId)) {
                updatedLines.add(line);
            }
        }

        return FileHandler.writeToFile(HALLS_FILE, updatedLines, false);
    }

    public boolean updateHallStatus(String hallId, String newStatus) {
        Hall hall = getHallById(hallId);
        if (hall != null) {
            hall.setStatus(newStatus);
            return updateHall(hall);
        }
        return false;
    }

    public List<Hall> filterHallsByType(String hallType) {
        return getAllHalls().stream()
                .filter(h -> h.getHallType().equalsIgnoreCase(hallType))
                .collect(Collectors.toList());
    }

    public List<Hall> filterHallsByCapacity(int minCapacity) {
        return getAllHalls().stream()
                .filter(h -> h.getCapacity() >= minCapacity)
                .collect(Collectors.toList());
    }

    public List<Hall> filterHallsByStatus(String status) {
        return getAllHalls().stream()
                .filter(h -> h.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }
}