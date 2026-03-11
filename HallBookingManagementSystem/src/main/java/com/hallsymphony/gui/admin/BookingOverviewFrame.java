package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.user.Administrator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookingOverviewFrame extends JPanel {

    private Administrator admin;
    private AdminController controller;

    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;
    private JButton refreshButton;

    public BookingOverviewFrame(Administrator admin) {
        this.admin = admin;
        this.controller = new AdminController();

        initializeUI();
        loadBookings("all");
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Show:"));

        filterCombo = new JComboBox<>(new String[]{"All Bookings", "Upcoming Bookings", "Past Bookings"});
        filterCombo.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            if (selected != null) {
                if (selected.equals("All Bookings")) {
                    loadBookings("all");
                } else if (selected.equals("Upcoming Bookings")) {
                    loadBookings("upcoming");
                } else {
                    loadBookings("past");
                }
            }
        });

        topPanel.add(filterCombo);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            loadBookings(selected != null ?
                    (selected.equals("All Bookings") ? "all" :
                            selected.equals("Upcoming Bookings") ? "upcoming" : "past") : "all");
        });

        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Booking ID", "Customer ID", "Hall ID", "Date", "Start Time", "End Time", "Total (RM)", "Status", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadBookings(String type) {
        tableModel.setRowCount(0);

        java.util.List<Booking> bookings;
        if ("all".equals(type)) {
            bookings = controller.getAllBookings();
        } else if ("upcoming".equals(type)) {
            bookings = controller.getUpcomingBookings();
        } else {
            bookings = controller.getPastBookings();
        }

        for (Booking booking : bookings) {
            Object[] row = {
                    booking.getBookingId(),
                    booking.getCustomerId(),
                    booking.getHallId(),
                    booking.getBookingDate(),
                    booking.getStartTime(),
                    booking.getEndTime(),
                    String.format("%.2f", booking.getTotalAmount()),
                    booking.getBookingStatus(),
                    booking.getRemarks()
            };
            tableModel.addRow(row);
        }
    }
}