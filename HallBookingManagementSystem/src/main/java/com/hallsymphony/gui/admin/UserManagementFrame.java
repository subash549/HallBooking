package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.user.Administrator;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.model.user.Scheduler;
import com.hallsymphony.model.user.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UserManagementFrame extends JPanel {

    private Administrator admin;
    private AdminController controller;

    private JTabbedPane tabbedPane;
    private JTable schedulersTable;
    private JTable customersTable;
    private DefaultTableModel schedulersModel;
    private DefaultTableModel customersModel;

    public UserManagementFrame(Administrator admin) {
        this.admin = admin;
        this.controller = new AdminController();

        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabbedPane = new JTabbedPane();

        // Schedulers panel
        JPanel schedulersPanel = createSchedulersPanel();
        tabbedPane.addTab("Scheduler Staff", schedulersPanel);

        // Customers panel
        JPanel customersPanel = createCustomersPanel();
        tabbedPane.addTab("Customers", customersPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createSchedulersPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Table
        String[] columns = {"User ID", "Full Name", "Email", "Staff ID", "Joined Date", "Status"};
        schedulersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        schedulersTable = new JTable(schedulersModel);
        schedulersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(schedulersTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addButton = new JButton("Add Scheduler");
        addButton.setBackground(new Color(0, 153, 76));
        addButton.setForeground(Color.WHITE);

        JButton editButton = new JButton("Edit");
        editButton.setBackground(new Color(255, 153, 0));
        editButton.setForeground(Color.WHITE);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);

        JButton blockButton = new JButton("Block/Unblock");
        blockButton.setBackground(new Color(102, 0, 204));
        blockButton.setForeground(Color.WHITE);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(blockButton);
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        addButton.addActionListener(e -> addScheduler());
        editButton.addActionListener(e -> editScheduler());
        deleteButton.addActionListener(e -> deleteScheduler());
        blockButton.addActionListener(e -> blockUser());
        refreshButton.addActionListener(e -> loadData());

        return panel;
    }

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Table
        String[] columns = {"User ID", "Full Name", "Email", "Phone", "Registration Date", "Status"};
        customersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customersTable = new JTable(customersModel);
        customersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(customersTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton blockButton = new JButton("Block User");
        blockButton.setBackground(new Color(255, 153, 0));
        blockButton.setForeground(Color.WHITE);

        JButton deleteButton = new JButton("Delete User");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(blockButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        blockButton.addActionListener(e -> blockUser());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> loadData());

        return panel;
    }

    private void loadData() {
        // Load schedulers
        schedulersModel.setRowCount(0);
        var schedulers = controller.getAllSchedulers();

        for (Scheduler s : schedulers) {
            Object[] row = {
                    s.getUserId(),
                    s.getFullName(),
                    s.getEmail(),
                    s.getStaffId(),
                    s.getJoinedDate(),
                    s.getStatus()
            };
            schedulersModel.addRow(row);
        }

        // Load customers
        customersModel.setRowCount(0);
        var customers = controller.getAllCustomers();

        for (Customer c : customers) {
            Object[] row = {
                    c.getUserId(),
                    c.getFullName(),
                    c.getEmail(),
                    c.getPhoneNumber(),
                    c.getRegistrationDate(),
                    c.getStatus()
            };
            customersModel.addRow(row);
        }
    }

    private void addScheduler() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField joinDateField = new JTextField(java.time.LocalDate.now().toString());

        Object[] message = {
                "Full Name:", nameField,
                "Email:", emailField,
                "Password:", passField,
                "Joined Date (yyyy-MM-dd):", joinDateField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Scheduler", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());
            String joinDate = joinDateField.getText().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || joinDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = controller.addScheduler(name, email, password, joinDate);

            if (success) {
                JOptionPane.showMessageDialog(this, "Scheduler added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add scheduler", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editScheduler() {
        int selectedRow = schedulersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a scheduler to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) schedulersModel.getValueAt(selectedRow, 0);
        User user = controller.getAllUsers().stream().filter(u -> u.getUserId().equals(userId)).findFirst().orElse(null);

        if (user instanceof Scheduler) {
            Scheduler scheduler = (Scheduler) user;

            JTextField nameField = new JTextField(scheduler.getFullName());
            JTextField emailField = new JTextField(scheduler.getEmail());
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"ACTIVE", "BLOCKED"});
            statusCombo.setSelectedItem(scheduler.getStatus());

            Object[] message = {
                    "Full Name:", nameField,
                    "Email:", emailField,
                    "Status:", statusCombo
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Edit Scheduler", JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                scheduler.setFullName(nameField.getText().trim());
                scheduler.setEmail(emailField.getText().trim());
                scheduler.setStatus((String) statusCombo.getSelectedItem());

                boolean success = controller.updateScheduler(scheduler);

                if (success) {
                    JOptionPane.showMessageDialog(this, "Scheduler updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update scheduler", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void deleteScheduler() {
        int selectedRow = schedulersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a scheduler to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) schedulersModel.getValueAt(selectedRow, 0);
        String name = (String) schedulersModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete scheduler: " + name + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = controller.deleteScheduler(userId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Scheduler deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete scheduler", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void blockUser() {
        int tabIndex = tabbedPane.getSelectedIndex();
        int selectedRow;
        String userId;
        String name;

        if (tabIndex == 0) { // Schedulers tab
            selectedRow = schedulersTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a scheduler", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            userId = (String) schedulersModel.getValueAt(selectedRow, 0);
            name = (String) schedulersModel.getValueAt(selectedRow, 1);
        } else { // Customers tab
            selectedRow = customersTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a customer", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            userId = (String) customersModel.getValueAt(selectedRow, 0);
            name = (String) customersModel.getValueAt(selectedRow, 1);
        }

        User user = controller.getAllUsers().stream().filter(u -> u.getUserId().equals(userId)).findFirst().orElse(null);

        if (user != null) {
            String newStatus = "ACTIVE".equals(user.getStatus()) ? "BLOCKED" : "ACTIVE";
            String action = "BLOCKED".equals(newStatus) ? "block" : "unblock";

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to " + action + " user: " + name + "?",
                    "Confirm " + (action.equals("block") ? "Block" : "Unblock"),
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                user.setStatus(newStatus);
                boolean success = controller.updateScheduler((Scheduler) user);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "User " + action + "ed successfully",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                }
            }
        }
    }

    private void deleteUser() {
        int selectedRow = customersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) customersModel.getValueAt(selectedRow, 0);
        String name = (String) customersModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete customer: " + name + "?\nThis action cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = controller.deleteUser(userId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Customer deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete customer", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}