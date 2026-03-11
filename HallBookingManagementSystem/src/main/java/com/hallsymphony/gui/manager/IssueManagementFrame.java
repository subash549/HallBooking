package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.user.Manager;
import com.hallsymphony.model.user.Scheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class IssueManagementFrame extends JPanel {

    private Manager manager;
    private ManagerController controller;

    private JTable issuesTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JButton assignButton;
    private JButton updateStatusButton;
    private JButton refreshButton;

    public IssueManagementFrame(Manager manager) {
        this.manager = manager;
        this.controller = new ManagerController();

        initializeUI();
        loadIssues("all");
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Filter by Status:"));

        statusFilter = new JComboBox<>(new String[]{"All Issues", "OPEN", "IN_PROGRESS", "DONE", "CLOSED", "CANCELLED"});
        statusFilter.addActionListener(e -> {
            String selected = (String) statusFilter.getSelectedItem();
            if (selected != null) {
                if (selected.equals("All Issues")) {
                    loadIssues("all");
                } else {
                    loadIssues(selected);
                }
            }
        });

        topPanel.add(statusFilter);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Issue ID", "Booking ID", "Customer ID", "Description", "Raised Date", "Status", "Assigned To"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        issuesTable = new JTable(tableModel);
        issuesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(issuesTable);
        scrollPane.setPreferredSize(new Dimension(900, 400));
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        assignButton = new JButton("Assign to Scheduler");
        assignButton.setBackground(new Color(0, 153, 76));
        assignButton.setForeground(Color.WHITE);

        updateStatusButton = new JButton("Update Status");
        updateStatusButton.setBackground(new Color(255, 153, 0));
        updateStatusButton.setForeground(Color.WHITE);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(assignButton);
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        assignButton.addActionListener(e -> assignIssue());
        updateStatusButton.addActionListener(e -> updateIssueStatus());
        refreshButton.addActionListener(e -> {
            String selected = (String) statusFilter.getSelectedItem();
            if (selected != null) {
                if (selected.equals("All Issues")) {
                    loadIssues("all");
                } else {
                    loadIssues(selected);
                }
            }
        });
    }

    private void loadIssues(String status) {
        tableModel.setRowCount(0);

        List<Issue> issues;
        if ("all".equals(status)) {
            issues = controller.getAllIssues();
        } else {
            issues = controller.getIssuesByStatus(status);
        }

        for (Issue issue : issues) {
            Object[] row = {
                    issue.getIssueId(),
                    issue.getBookingId(),
                    issue.getCustomerId(),
                    issue.getDescription(),
                    issue.getRaisedDate(),
                    issue.getIssueStatus(),
                    issue.getAssignedTo() != null ? issue.getAssignedTo() : "Unassigned"
            };
            tableModel.addRow(row);
        }
    }

    private void assignIssue() {
        int selectedRow = issuesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an issue to assign",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String issueId = (String) tableModel.getValueAt(selectedRow, 0);
        String currentAssignee = (String) tableModel.getValueAt(selectedRow, 6);

        // Get list of schedulers
        List<Scheduler> schedulers = controller.getAllSchedulers();
        if (schedulers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No schedulers available",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] schedulerNames = schedulers.stream()
                .map(s -> s.getFullName() + " (" + s.getStaffId() + ")")
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(this,
                "Select scheduler to assign:",
                "Assign Issue",
                JOptionPane.QUESTION_MESSAGE,
                null,
                schedulerNames,
                schedulerNames[0]);

        if (selected != null) {
            String schedulerId = selected.substring(selected.indexOf("(") + 1, selected.indexOf(")"));

            boolean success = controller.assignIssueToScheduler(issueId, schedulerId);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Issue assigned successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                String selectedFilter = (String) statusFilter.getSelectedItem();
                if (selectedFilter != null) {
                    if (selectedFilter.equals("All Issues")) {
                        loadIssues("all");
                    } else {
                        loadIssues(selectedFilter);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to assign issue",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateIssueStatus() {
        int selectedRow = issuesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an issue to update",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String issueId = (String) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 5);

        String[] options = {"OPEN", "IN_PROGRESS", "DONE", "CLOSED", "CANCELLED"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
                "Select new status:",
                "Update Issue Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                currentStatus);

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            boolean success = controller.updateIssueStatus(issueId, newStatus);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Issue status updated successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                String selectedFilter = (String) statusFilter.getSelectedItem();
                if (selectedFilter != null) {
                    if (selectedFilter.equals("All Issues")) {
                        loadIssues("all");
                    } else {
                        loadIssues(selectedFilter);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update issue status",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}