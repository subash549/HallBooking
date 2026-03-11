package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.exception.BookingNotAllowedException;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.util.DateTimeUtil;
import com.hallsymphony.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookingDialog extends JDialog {

    private Customer customer;
    private String hallId;
    private String hallName;
    private double ratePerHour;
    private CustomerController controller;

    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextArea remarksArea;
    private JLabel totalLabel;
    private JButton calculateButton;
    private JButton bookButton;
    private JButton cancelButton;

    public BookingDialog(JFrame parent, Customer customer, String hallId, String hallName, double ratePerHour) {
        super(parent, "Book Hall - " + hallName, true);
        this.customer = customer;
        this.hallId = hallId;
        this.hallName = hallName;
        this.ratePerHour = ratePerHour;
        this.controller = new CustomerController();

        initializeUI();
    }

    private void initializeUI() {
        setSize(450, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Hall info
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel hallInfoLabel = new JLabel("Booking for: " + hallName + " (RM " + ratePerHour + "/hour)");
        hallInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(hallInfoLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Booking Date (yyyy-MM-dd):"), gbc);

        gbc.gridx = 1;
        dateField = new JTextField(15);
        dateField.setText(LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_DATE));
        mainPanel.add(dateField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Start Time (HH:mm):"), gbc);

        gbc.gridx = 1;
        startTimeField = new JTextField(15);
        startTimeField.setText("09:00");
        mainPanel.add(startTimeField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("End Time (HH:mm):"), gbc);

        gbc.gridx = 1;
        endTimeField = new JTextField(15);
        endTimeField.setText("12:00");
        mainPanel.add(endTimeField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Remarks:"), gbc);

        gbc.gridx = 1;
        remarksArea = new JTextArea(3, 15);
        JScrollPane scrollPane = new JScrollPane(remarksArea);
        mainPanel.add(scrollPane, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        calculateButton = new JButton("Calculate Total");
        mainPanel.add(calculateButton, gbc);

        gbc.gridx = 1;
        totalLabel = new JLabel("Total: RM 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(totalLabel, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        bookButton = new JButton("Confirm Booking");
        bookButton.setBackground(new Color(0, 153, 76));
        bookButton.setForeground(Color.WHITE);

        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        calculateButton.addActionListener(e -> calculateTotal());
        bookButton.addActionListener(e -> makeBooking());
        cancelButton.addActionListener(e -> dispose());
    }

    private void calculateTotal() {
        try {
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();

            if (!ValidationUtil.validateTimeRange(startTime, endTime)) {
                JOptionPane.showMessageDialog(this,
                        "End time must be after start time",
                        "Invalid Time",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!DateTimeUtil.isWithinOperatingHours(startTime, endTime)) {
                JOptionPane.showMessageDialog(this,
                        "Booking must be within operating hours (8:00 AM - 6:00 PM)",
                        "Invalid Time",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int hours = DateTimeUtil.calculateHours(startTime, endTime);
            double total = hours * ratePerHour;

            totalLabel.setText(String.format("Total: RM %.2f", total));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid time format. Use HH:mm (e.g., 09:00)",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void makeBooking() {
        try {
            String bookingDate = dateField.getText().trim();
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();
            String remarks = remarksArea.getText().trim();

            // Validate
            if (bookingDate.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in all required fields",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!ValidationUtil.validateTimeRange(startTime, endTime)) {
                JOptionPane.showMessageDialog(this,
                        "End time must be after start time",
                        "Invalid Time",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!DateTimeUtil.isWithinOperatingHours(startTime, endTime)) {
                JOptionPane.showMessageDialog(this,
                        "Booking must be within operating hours (8:00 AM - 6:00 PM)",
                        "Invalid Time",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create booking
            Booking booking = controller.createBooking(
                    customer.getUserId(), hallId, bookingDate, startTime, endTime, remarks
            );

            if (booking != null) {
                JOptionPane.showMessageDialog(this,
                        "Booking created successfully! Proceed to payment.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Open payment frame
                new PaymentFrame((JFrame) getParent(), customer, booking).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to create booking",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (BookingNotAllowedException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "An error occurred: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}