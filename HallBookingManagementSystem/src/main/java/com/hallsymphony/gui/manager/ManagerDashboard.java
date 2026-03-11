package com.hallsymphony.gui.manager;

import com.hallsymphony.model.user.Manager;

import javax.swing.*;
import java.awt.*;

public class ManagerDashboard extends JFrame {

    private Manager manager;
    private JTabbedPane tabbedPane;

    public ManagerDashboard(Manager manager) {
        this.manager = manager;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hall Symphony - Manager Dashboard (Welcome " + manager.getFullName() + ")");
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
        tabbedPane.addTab("Sales Dashboard", new SalesDashboardFrame(manager));
        tabbedPane.addTab("Issue Management", new IssueManagementFrame(manager));

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(Color.LIGHT_GRAY);
        statusBar.add(new JLabel("Logged in as: " + manager.getFullName() + " | Manager ID: " + manager.getStaffId()));
        add(statusBar, BorderLayout.SOUTH);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            manager.logout();
            new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}