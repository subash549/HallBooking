package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

public class CustomerProfilePanel extends JPanel {

    private Customer customer;
    private CustomerController controller;
    private JFrame parentFrame;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea addressArea;
    private JButton updateButton;

    public CustomerProfilePanel(Customer customer, JFrame parentFrame) {
        this.customer = customer;
        this.controller = new CustomerController();
        this.parentFrame = parentFrame;
        initializeUI();
        loadProfileData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("My Profile", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("User ID:"), gbc);

        gbc.gridx = 1;
        JTextField idField = new JTextField(20);
        idField.setText(customer.getUserId());
        idField.setEditable(false);
        formPanel.add(idField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Phone Number:"), gbc);

        gbc.gridx = 1;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Address:"), gbc);

        gbc.gridx = 1;
        addressArea = new JTextArea(3, 20);
        JScrollPane scrollPane = new JScrollPane(addressArea);
        formPanel.add(scrollPane, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Registration Date:"), gbc);

        gbc.gridx = 1;
        JTextField regDateField = new JTextField(20);
        regDateField.setText(customer.getRegistrationDate());
        regDateField.setEditable(false);
        formPanel.add(regDateField, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        updateButton = new JButton("Update Profile");
        updateButton.setBackground(new Color(0, 153, 76));
        updateButton.setForeground(Color.WHITE);
        updateButton.setPreferredSize(new Dimension(150, 40));

        buttonPanel.add(updateButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listener
        updateButton.addActionListener(e -> updateProfile());
    }

    private void loadProfileData() {
        nameField.setText(customer.getFullName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhoneNumber());
        addressArea.setText(customer.getAddress());
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressArea.getText().trim();

        // Validation
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address",
                    "Invalid Email",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidPhoneNumber(phone)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid phone number (10-11 digits)",
                    "Invalid Phone",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Update customer object
        customer.setFullName(name);
        customer.setEmail(email);
        customer.setPhoneNumber(phone);
        customer.setAddress(address);

        // Save to file
        boolean success = controller.updateCustomerProfile(customer);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Profile updated successfully",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            // Update window title
            if (parentFrame != null) {
                parentFrame.setTitle("Hall Symphony - Customer Dashboard (Welcome " + name + ")");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update profile",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}