package com.hallsymphony;

import com.hallsymphony.gui.login.LoginFrame;
import com.hallsymphony.util.FileHandler;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize data files
        initializeDataFiles();

        // Run GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static void initializeDataFiles() {
        // Create data directory and files if they don't exist
        FileHandler.ensureDataDirectoryExists();

        // Initialize sample data if files are empty
        initializeSampleUsers();
        initializeSampleHalls();
    }

    private static void initializeSampleUsers() {
        if (FileHandler.isFileEmpty("users.txt")) {
            // Add default admin
            String adminData = "ADMIN001;Admin User;admin@hallsymphony.com;admin123;ACTIVE;STAFF;ADMIN;STAFF001;2024-01-01";
            FileHandler.writeToFile("users.txt", adminData, true);

            // Add default manager
            String managerData = "MANAGER001;Manager User;manager@hallsymphony.com;manager123;ACTIVE;STAFF;MANAGER;STAFF002;2024-01-01";
            FileHandler.writeToFile("users.txt", managerData, true);

            // Add default scheduler
            String schedulerData = "SCHED001;Scheduler User;scheduler@hallsymphony.com;scheduler123;ACTIVE;STAFF;SCHEDULER;STAFF003;2024-01-01";
            FileHandler.writeToFile("users.txt", schedulerData, true);

            // Add sample customer
            String customerData = "CUST001;John Customer;john@email.com;password123;ACTIVE;CUSTOMER;0123456789;123 Main St;2024-01-01";
            FileHandler.writeToFile("users.txt", customerData, true);
        }
    }

    private static void initializeSampleHalls() {
        if (FileHandler.isFileEmpty("halls.txt")) {
            // Add auditorium
            String auditoriumData = "HALL001;Grand Auditorium;AUDITORIUM;1000;300.00;AVAILABLE";
            FileHandler.writeToFile("halls.txt", auditoriumData, true);

            // Add banquet hall
            String banquetData = "HALL002;Royal Banquet;BANQUET;300;100.00;AVAILABLE";
            FileHandler.writeToFile("halls.txt", banquetData, true);

            // Add meeting room
            String meetingData = "HALL003;Executive Meeting;MEETING;30;50.00;AVAILABLE";
            FileHandler.writeToFile("halls.txt", meetingData, true);
        }
    }
}