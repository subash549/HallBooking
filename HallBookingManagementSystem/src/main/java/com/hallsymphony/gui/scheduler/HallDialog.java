package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class HallDialog extends JDialog {

    private SchedulerController controller;
    private Hall hall;
    private boolean saved = false;

    private JTextField nameField;
    private JComboBox<String> typeCombo;
    private JTextField capacityField;
    private JTextField rateField;
    private JComboBox<String> statusCombo;
    private JButton saveButton;
    private JButton cancelButton;

    public HallDialog(JFrame parent, Hall hall) {
        super(parent, hall == null ? "Add New Hall" : "Edit Hall", true);
        this.controller = new SchedulerController();
        this.hall = hall;

        initializeUI();

        if (hall != null) {
            loadHallData();
        }
    }

    private void initializeUI() {
        setSize(400, 350);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Hall Name:"), gbc);

        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Hall Type:"), gbc);

        gbc.gridx = 1;
        typeCombo = new JComboBox<>(new String[]{"AUDITORIUM", "BANQUET", "MEETING"});
        formPanel.add(typeCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Capacity:"), gbc);

        gbc.gridx = 1;
        capacityField = new JTextField(20);
        formPanel.add(capacityField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Rate per Hour (RM):"), gbc);

        gbc.gridx = 1;
        rateField = new JTextField(20);
        formPanel.add(rateField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        statusCombo = new JComboBox<>(new String[]{"AVAILABLE", "MAINTENANCE", "BOOKED"});
        formPanel.add(statusCombo, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        saveButton = new JButton("Save");
        saveButton.setBackground(new Color(0, 153, 76));
        saveButton.setForeground(Color.WHITE);

        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        saveButton.addActionListener(e -> saveHall());
        cancelButton.addActionListener(e -> dispose());
    }

    private void loadHallData() {
        nameField.setText(hall.getHallName());
        typeCombo.setSelectedItem(hall.getHallType());
        capacityField.setText(String.valueOf(hall.getCapacity()));
        rateField.setText(String.valueOf(hall.getRatePerHour()));
        statusCombo.setSelectedItem(hall.getStatus());
    }

    private void saveHall() {
        String name = nameField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();
        String capacityStr = capacityField.getText().trim();
        String rateStr = rateField.getText().trim();
        String status = (String) statusCombo.getSelectedItem();

        // Validation
        if (name.isEmpty() || capacityStr.isEmpty() || rateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int capacity;
        double rate;

        try {
            capacity = Integer.parseInt(capacityStr);
            rate = Double.parseDouble(rateStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Capacity must be a number and rate must be a valid decimal",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isPositiveInteger(capacity)) {
            JOptionPane.showMessageDialog(this,
                    "Capacity must be a positive number",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isPositiveNumber(rate)) {
            JOptionPane.showMessageDialog(this,
                    "Rate must be a positive number",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success;

        if (hall == null) {
            // Add new hall
            success = controller.addHall(name, type, capacity, rate);
        } else {
            // Update existing hall
            hall.setHallName(name);
            hall.setHallType(type);
            hall.setCapacity(capacity);
            hall.setRatePerHour(rate);
            hall.setStatus(status);
            success = controller.updateHall(hall);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                    hall == null ? "Hall added successfully" : "Hall updated successfully",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Operation failed",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}