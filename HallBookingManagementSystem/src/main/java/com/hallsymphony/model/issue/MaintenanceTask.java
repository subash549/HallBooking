package com.hallsymphony.model.issue;

public class MaintenanceTask {
    private String taskId;
    private String issueId;
    private String schedulerId;
    private String startDateTime;
    private String endDateTime;
    private String taskStatus; // PENDING, IN_PROGRESS, COMPLETED
    private String remarks;

    public MaintenanceTask(String taskId, String issueId, String schedulerId, String startDateTime,
                           String endDateTime, String taskStatus, String remarks) {
        this.taskId = taskId;
        this.issueId = issueId;
        this.schedulerId = schedulerId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.taskStatus = taskStatus;
        this.remarks = remarks;
    }

    public void assignTask() {
        this.taskStatus = "PENDING";
    }

    public void updateTaskStatus(String newStatus) {
        this.taskStatus = newStatus;
    }

    public void completeTask() {
        this.taskStatus = "COMPLETED";
    }

    // Getters and Setters
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getIssueId() { return issueId; }
    public void setIssueId(String issueId) { this.issueId = issueId; }

    public String getSchedulerId() { return schedulerId; }
    public void setSchedulerId(String schedulerId) { this.schedulerId = schedulerId; }

    public String getStartDateTime() { return startDateTime; }
    public void setStartDateTime(String startDateTime) { this.startDateTime = startDateTime; }

    public String getEndDateTime() { return endDateTime; }
    public void setEndDateTime(String endDateTime) { this.endDateTime = endDateTime; }

    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return taskId + ";" + issueId + ";" + schedulerId + ";" + startDateTime + ";" +
                endDateTime + ";" + taskStatus + ";" + remarks;
    }
}