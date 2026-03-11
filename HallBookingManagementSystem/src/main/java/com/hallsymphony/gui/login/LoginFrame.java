package com.hallsymphony.gui.login;

import com.hallsymphony.controller.LoginController;
import com.hallsymphony.exception.InvalidLoginException;
import com.hallsymphony.model.user.*;
import com.hallsymphony.gui.customer.CustomerDashboard;
import com.hallsymphony.gui.scheduler.SchedulerDashboard;
import com.hallsymphony.gui.admin.AdminDashboard;
import com.hallsymphony.gui.manager.ManagerDashboard;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private LoginController loginController;

    public LoginFrame() {
        this.loginController = new LoginController();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hall Symphony - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Hall Booking Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Email
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 153, 76));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(100, 35));

        registerButton = new JButton("Register");
        registerButton.setBackground(new Color(0, 102, 204));
        registerButton.setForeground(Color.BLACK);
        registerButton.setFocusPainted(false);
        registerButton.setPreferredSize(new Dimension(100, 35));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        // Add components
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Add action listeners
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> openRegisterFrame());

        // Enter key listener
        passwordField.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both email and password",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = loginController.handleLogin(email, password);
            String destination = loginController.redirectUserByRole(user);

            // Open appropriate dashboard
            switch (destination) {
                case "CUSTOMER_DASHBOARD":
                    new CustomerDashboard((Customer) user).setVisible(true);
                    break;
                case "SCHEDULER_DASHBOARD":
                    new SchedulerDashboard((Scheduler) user).setVisible(true);
                    break;
                case "ADMIN_DASHBOARD":
                    new AdminDashboard((Administrator) user).setVisible(true);
                    break;
                case "MANAGER_DASHBOARD":
                    new ManagerDashboard((Manager) user).setVisible(true);
                    break;
                default:
                    JOptionPane.showMessageDialog(this,
                            "Unknown user role",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
            }

            this.dispose(); // Close login window

        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterFrame() {
        // Open registration frame (would be implemented separately)
        JOptionPane.showMessageDialog(this,
                "Registration feature will be implemented",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }
}