package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.issue.MaintenanceTask;
import com.hallsymphony.model.user.Scheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MaintenanceFrame extends JPanel {

    private Scheduler scheduler;
    private SchedulerController controller;

    private JTable issuesTable;
    private JTable tasksTable;
    private DefaultTableModel issuesModel;
    private DefaultTableModel tasksModel;
    private JButton assignButton;
    private JButton updateTaskButton;
    private JButton refreshButton;

    public MaintenanceFrame(Scheduler scheduler) {
        this.scheduler = scheduler;
        this.controller = new SchedulerController();

        initializeUI();
        loadIssues();
        loadTasks();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Split pane for issues and tasks
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Issues panel
        JPanel issuesPanel = createIssuesPanel();
        splitPane.setTopComponent(issuesPanel);

        // Tasks panel
        JPanel tasksPanel = createTasksPanel();
        splitPane.setBottomComponent(tasksPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createIssuesPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Open Issues"));

        // Table
        String[] columns = {"Issue ID", "Booking ID", "Description", "Raised Date", "Status"};
        issuesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        issuesTable = new JTable(issuesModel);
        issuesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(issuesTable);
        scrollPane.setPreferredSize(new Dimension(900, 150));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        assignButton = new JButton("Assign to Me");
        assignButton.setBackground(new Color(0, 153, 76));
        assignButton.setForeground(Color.WHITE);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(assignButton);
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        assignButton.addActionListener(e -> assignIssue());
        refreshButton.addActionListener(e -> {
            loadIssues();
            loadTasks();
        });

        return panel;
    }

    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("My Maintenance Tasks"));

        // Table
        String[] columns = {"Task ID", "Issue ID", "Start Time", "End Time", "Status", "Remarks"};
        tasksModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tasksTable = new JTable(tasksModel);
        tasksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tasksTable);
        scrollPane.setPreferredSize(new Dimension(900, 150));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        updateTaskButton = new JButton("Update Status");
        updateTaskButton.setBackground(new Color(255, 153, 0));
        updateTaskButton.setForeground(Color.WHITE);

        buttonPanel.add(updateTaskButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        updateTaskButton.addActionListener(e -> updateTaskStatus());

        return panel;
    }

    private void loadIssues() {
        issuesModel.setRowCount(0);
        var issues = controller.getIssuesForMaintenance();

        for (Issue issue : issues) {
            Object[] row = {
                    issue.getIssueId(),
                    issue.getBookingId(),
                    issue.getDescription(),
                    issue.getRaisedDate(),
                    issue.getIssueStatus()
            };
            issuesModel.addRow(row);
        }
    }

    private void loadTasks() {
        tasksModel.setRowCount(0);
        var tasks = controller.getAllMaintenanceTasks();

        for (MaintenanceTask task : tasks) {
            if (scheduler.getStaffId().equals(task.getSchedulerId())) {
                Object[] row = {
                        task.getTaskId(),
                        task.getIssueId(),
                        task.getStartDateTime(),
                        task.getEndDateTime(),
                        task.getTaskStatus(),
                        task.getRemarks()
                };
                tasksModel.addRow(row);
            }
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

        String issueId = (String) issuesModel.getValueAt(selectedRow, 0);
        String description = (String) issuesModel.getValueAt(selectedRow, 2);

        // Show task creation dialog
        String startDateTime = JOptionPane.showInputDialog(this,
                "Enter start date/time (yyyy-MM-dd HH:mm):",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        if (startDateTime == null || startDateTime.trim().isEmpty()) {
            return;
        }

        String endDateTime = JOptionPane.showInputDialog(this,
                "Enter end date/time (yyyy-MM-dd HH:mm):",
                LocalDateTime.now().plusHours(2).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        if (endDateTime == null || endDateTime.trim().isEmpty()) {
            return;
        }

        String remarks = JOptionPane.showInputDialog(this,
                "Enter remarks (optional):",
                "Maintenance: " + description.substring(0, Math.min(30, description.length())) + "...");

        MaintenanceTask task = controller.createMaintenanceTask(
                issueId, scheduler.getStaffId(), startDateTime, endDateTime, remarks != null ? remarks : ""
        );

        if (task != null) {
            JOptionPane.showMessageDialog(this,
                    "Task assigned successfully!\nTask ID: " + task.getTaskId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadIssues();
            loadTasks();
        }
    }

    private void updateTaskStatus() {
        int selectedRow = tasksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to update",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String taskId = (String) tasksModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tasksModel.getValueAt(selectedRow, 4);

        String[] options = {"PENDING", "IN_PROGRESS", "COMPLETED"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
                "Select new status:",
                "Update Task Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                currentStatus);

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            boolean success = controller.updateMaintenanceTaskStatus(taskId, newStatus);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Task status updated successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update task status",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}