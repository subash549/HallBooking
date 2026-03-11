package com.hallsymphony.service;

import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.issue.MaintenanceTask;
import com.hallsymphony.model.user.Scheduler;
import com.hallsymphony.util.FileHandler;
import com.hallsymphony.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class IssueService {

    private static final String ISSUES_FILE = "issues.txt";
    private static final String MAINTENANCE_FILE = "maintenance.txt";

    public Issue createIssue(String bookingId, String customerId, String description) {
        String issueId = IdGenerator.generateIssueId();
        String raisedDate = java.time.LocalDateTime.now().toString();

        Issue issue = new Issue(issueId, bookingId, customerId, description, raisedDate, "OPEN", null);

        String issueData = issue.toString();
        FileHandler.writeToFile(ISSUES_FILE, issueData, true);

        return issue;
    }

    public List<Issue> getAllIssues() {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = FileHandler.readFromFile(ISSUES_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 7) {
                Issue issue = new Issue(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6]
                );
                issues.add(issue);
            }
        }
        return issues;
    }

    public Issue getIssueById(String issueId) {
        for (Issue issue : getAllIssues()) {
            if (issue.getIssueId().equals(issueId)) {
                return issue;
            }
        }
        return null;
    }

    public List<Issue> getIssuesByCustomer(String customerId) {
        return getAllIssues().stream()
                .filter(i -> i.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public List<Issue> getIssuesByStatus(String status) {
        return getAllIssues().stream()
                .filter(i -> i.getIssueStatus().equals(status))
                .collect(Collectors.toList());
    }

    public boolean assignIssueToScheduler(String issueId, String schedulerId) {
        Issue issue = getIssueById(issueId);
        if (issue != null) {
            issue.setAssignedTo(schedulerId);
            issue.setIssueStatus("IN_PROGRESS");
            return updateIssue(issue);
        }
        return false;
    }

    public boolean updateIssueStatus(String issueId, String newStatus) {
        Issue issue = getIssueById(issueId);
        if (issue != null) {
            issue.setIssueStatus(newStatus);
            return updateIssue(issue);
        }
        return false;
    }

    private boolean updateIssue(Issue issue) {
        List<String> lines = FileHandler.readFromFile(ISSUES_FILE);
        List<String> updatedLines = new ArrayList<>();
        boolean updated = false;

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 1 && parts[0].equals(issue.getIssueId())) {
                updatedLines.add(issue.toString());
                updated = true;
            } else {
                updatedLines.add(line);
            }
        }

        if (updated) {
            return FileHandler.writeToFile(ISSUES_FILE, updatedLines, false);
        }
        return false;
    }

    // Maintenance Task methods
    public MaintenanceTask createMaintenanceTask(String issueId, String schedulerId,
                                                 String startDateTime, String endDateTime, String remarks) {
        String taskId = IdGenerator.generateTaskId();

        MaintenanceTask task = new MaintenanceTask(taskId, issueId, schedulerId, startDateTime,
                endDateTime, "PENDING", remarks);

        String taskData = task.toString();
        FileHandler.writeToFile(MAINTENANCE_FILE, taskData, true);

        return task;
    }

    public List<MaintenanceTask> getAllMaintenanceTasks() {
        List<MaintenanceTask> tasks = new ArrayList<>();
        List<String> lines = FileHandler.readFromFile(MAINTENANCE_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 7) {
                MaintenanceTask task = new MaintenanceTask(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6]
                );
                tasks.add(task);
            }
        }
        return tasks;
    }

    public boolean updateMaintenanceTaskStatus(String taskId, String newStatus) {
        List<MaintenanceTask> tasks = getAllMaintenanceTasks();
        List<String> updatedLines = new ArrayList<>();
        boolean updated = false;

        for (MaintenanceTask task : tasks) {
            if (task.getTaskId().equals(taskId)) {
                task.setTaskStatus(newStatus);
                updatedLines.add(task.toString());
                updated = true;
            } else {
                updatedLines.add(task.toString());
            }
        }

        if (updated) {
            return FileHandler.writeToFile(MAINTENANCE_FILE, updatedLines, false);
        }
        return false;
    }
}