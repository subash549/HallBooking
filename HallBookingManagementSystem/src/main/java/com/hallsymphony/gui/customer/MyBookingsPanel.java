package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.exception.BookingNotAllowedException;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.user.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyBookingsPanel extends JPanel {

    private Customer customer;
    private CustomerController controller;
    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    private JButton cancelButton;
    private JButton refreshButton;
    private JComboBox<String> filterCombo;

    public MyBookingsPanel(Customer customer) {
        this.customer = customer;
        this.controller = new CustomerController();
        initializeUI();
        loadBookings("upcoming");
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Show:"));

        filterCombo = new JComboBox<>(new String[]{"Upcoming Bookings", "Past Bookings", "All Bookings"});
        filterCombo.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            if (selected != null) {
                if (selected.equals("Upcoming Bookings")) {
                    loadBookings("upcoming");
                } else if (selected.equals("Past Bookings")) {
                    loadBookings("past");
                } else {
                    loadBookings("all");
                }
            }
        });

        topPanel.add(filterCombo);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Booking ID", "Date", "Start Time", "End Time", "Total (RM)", "Status", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingsTable = new JTable(tableModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsTable.getSelectionModel().addListSelectionListener(e -> {
            updateCancelButtonState();
        });

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        cancelButton = new JButton("Cancel Booking");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setEnabled(false);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(cancelButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        cancelButton.addActionListener(e -> cancelSelectedBooking());
        refreshButton.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            if (selected != null) {
                if (selected.equals("Upcoming Bookings")) {
                    loadBookings("upcoming");
                } else if (selected.equals("Past Bookings")) {
                    loadBookings("past");
                } else {
                    loadBookings("all");
                }
            }
        });
    }

    private void loadBookings(String type) {
        tableModel.setRowCount(0);
        List<Booking> bookings;

        if (type.equals("upcoming")) {
            bookings = controller.getCustomerUpcomingBookings(customer.getUserId());
        } else if (type.equals("past")) {
            bookings = controller.getCustomerPastBookings(customer.getUserId());
        } else {
            bookings = controller.getCustomerUpcomingBookings(customer.getUserId());
            bookings.addAll(controller.getCustomerPastBookings(customer.getUserId()));
        }

        for (Booking booking : bookings) {
            Object[] row = {
                    booking.getBookingId(),
                    booking.getBookingDate(),
                    booking.getStartTime(),
                    booking.getEndTime(),
                    String.format("%.2f", booking.getTotalAmount()),
                    booking.getBookingStatus(),
                    booking.getRemarks()
            };
            tableModel.addRow(row);
        }

        updateCancelButtonState();
    }

    private void updateCancelButtonState() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow >= 0) {
            String status = (String) tableModel.getValueAt(selectedRow, 5);
            cancelButton.setEnabled("CONFIRMED".equals(status));
        } else {
            cancelButton.setEnabled(false);
        }
    }

    private void cancelSelectedBooking() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        String bookingId = (String) tableModel.getValueAt(selectedRow, 0);
        String bookingDate = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel booking " + bookingId + "?\n" +
                        "Booking Date: " + bookingDate + "\n\n" +
                        "Note: Cancellation must be at least 3 days before the booking date.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = controller.cancelBooking(bookingId);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Booking cancelled successfully",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Refresh the list
                    String selected = (String) filterCombo.getSelectedItem();
                    if (selected != null) {
                        if (selected.equals("Upcoming Bookings")) {
                            loadBookings("upcoming");
                        } else if (selected.equals("Past Bookings")) {
                            loadBookings("past");
                        } else {
                            loadBookings("all");
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to cancel booking",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (BookingNotAllowedException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Cancellation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}