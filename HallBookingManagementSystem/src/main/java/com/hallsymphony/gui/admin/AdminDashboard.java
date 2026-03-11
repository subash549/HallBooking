package com.hallsymphony.gui.admin;

import com.hallsymphony.model.user.Administrator;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private Administrator admin;
    private JTabbedPane tabbedPane;

    public AdminDashboard(Administrator admin) {
        this.admin = admin;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hall Symphony - Admin Dashboard (Welcome " + admin.getFullName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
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

        menuBar.add(fileMenu);

        setJMenuBar(menuBar);

        // Main content
        tabbedPane = new JTabbedPane();

        // Add tabs
        tabbedPane.addTab("Staff Management", new UserManagementFrame(admin));
        tabbedPane.addTab("Booking Overview", new BookingOverviewFrame(admin));

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(Color.LIGHT_GRAY);
        statusBar.add(new JLabel("Logged in as: " + admin.getFullName() + " | Admin ID: " + admin.getStaffId()));
        add(statusBar, BorderLayout.SOUTH);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            admin.logout();
            new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}