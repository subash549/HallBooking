package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.user.Customer;

import javax.swing.*;
import java.awt.*;

public class IssueFrame extends JPanel {

    private Customer customer;
    private CustomerController controller;

    private JComboBox<String> bookingCombo;
    private JTextArea descriptionArea;
    private JButton submitButton;

    public IssueFrame(Customer customer) {
        this.customer = customer;
        this.controller = new CustomerController();

        initializeUI();
        loadBookings();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Raise an Issue", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Select Booking:"), gbc);

        gbc.gridx = 1;
        bookingCombo = new JComboBox<>();
        bookingCombo.setPreferredSize(new Dimension(200, 25));
        formPanel.add(bookingCombo, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Issue Description:"), gbc);

        gbc.gridx = 1;
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        formPanel.add(scrollPane, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("Please describe the issue in detail. Our team will respond within 24 hours.");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        formPanel.add(noteLabel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        submitButton = new JButton("Submit Issue");
        submitButton.setBackground(new Color(0, 153, 76));
        submitButton.setForeground(Color.WHITE);
        submitButton.setPreferredSize(new Dimension(150, 40));

        buttonPanel.add(submitButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listener
        submitButton.addActionListener(e -> submitIssue());
    }

    private void loadBookings() {
        var bookings = controller.getCustomerPastBookings(customer.getUserId());

        bookingCombo.removeAllItems();
        bookingCombo.addItem("Select a booking...");

        for (var booking : bookings) {
            if ("COMPLETED".equals(booking.getBookingStatus()) || "CONFIRMED".equals(booking.getBookingStatus())) {
                bookingCombo.addItem(booking.getBookingId() + " - " + booking.getBookingDate());
            }
        }
    }

    private void submitIssue() {
        if (bookingCombo.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please describe the issue",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selected = (String) bookingCombo.getSelectedItem();
        String bookingId = selected.split(" - ")[0];

        Issue issue = controller.raiseIssue(bookingId, customer.getUserId(), description);

        if (issue != null) {
            JOptionPane.showMessageDialog(this,
                    "Issue raised successfully!\nIssue ID: " + issue.getIssueId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            // Clear form
            bookingCombo.setSelectedIndex(0);
            descriptionArea.setText("");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to raise issue. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}