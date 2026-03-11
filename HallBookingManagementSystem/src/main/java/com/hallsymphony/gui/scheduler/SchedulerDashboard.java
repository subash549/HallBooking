package com.hallsymphony.gui.scheduler;

import com.hallsymphony.model.user.Scheduler;

import javax.swing.*;
import java.awt.*;

public class SchedulerDashboard extends JFrame {

    private Scheduler scheduler;
    private JTabbedPane tabbedPane;

    public SchedulerDashboard(Scheduler scheduler) {
        this.scheduler = scheduler;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hall Symphony - Scheduler Dashboard (Welcome " + scheduler.getFullName() + ")");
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
        tabbedPane.addTab("Hall Management", new HallManagementFrame(scheduler));
        tabbedPane.addTab("Maintenance Schedule", new MaintenanceFrame(scheduler));

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(Color.LIGHT_GRAY);
        statusBar.add(new JLabel("Logged in as: " + scheduler.getFullName() + " | Staff ID: " + scheduler.getStaffId()));
        add(statusBar, BorderLayout.SOUTH);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            scheduler.logout();
            new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}