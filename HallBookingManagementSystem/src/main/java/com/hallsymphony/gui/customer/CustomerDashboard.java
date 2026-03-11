package com.hallsymphony.gui.customer;

import com.hallsymphony.model.user.Customer;

import javax.swing.*;
import java.awt.*;

public class CustomerDashboard extends JFrame {

    private Customer customer;
    private JTabbedPane tabbedPane;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hall Symphony - Customer Dashboard (Welcome " + customer.getFullName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Create menu bar
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");

        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);

        // Main content
        tabbedPane = new JTabbedPane();

        // Add tabs
        tabbedPane.addTab("Available Halls", new AvailableHallsPanel(customer));
        tabbedPane.addTab("My Bookings", new MyBookingsPanel(customer));
        tabbedPane.addTab("Profile", new CustomerProfilePanel(customer, this));
        tabbedPane.addTab("Raise Issue", new IssueFrame(customer));

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(Color.LIGHT_GRAY);
        statusBar.add(new JLabel("Logged in as: " + customer.getFullName() + " | Customer ID: " + customer.getUserId()));
        add(statusBar, BorderLayout.SOUTH);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            customer.logout();
            new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}