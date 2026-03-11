package com.hallsymphony.model.issue;

public class Issue {
    private String issueId;
    private String bookingId;
    private String customerId;
    private String description;
    private String raisedDate;
    private String issueStatus; // OPEN, IN_PROGRESS, DONE, CLOSED, CANCELLED
    private String assignedTo; // schedulerId

    public Issue(String issueId, String bookingId, String customerId, String description,
                 String raisedDate, String issueStatus, String assignedTo) {
        this.issueId = issueId;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.description = description;
        this.raisedDate = raisedDate;
        this.issueStatus = issueStatus;
        this.assignedTo = assignedTo;
    }

    public void raise() {
        this.issueStatus = "OPEN";
    }

    public void updateStatus(String newStatus) {
        this.issueStatus = newStatus;
    }

    public void closeIssue() {
        this.issueStatus = "CLOSED";
    }

    // Getters and Setters
    public String getIssueId() { return issueId; }
    public void setIssueId(String issueId) { this.issueId = issueId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRaisedDate() { return raisedDate; }
    public void setRaisedDate(String raisedDate) { this.raisedDate = raisedDate; }

    public String getIssueStatus() { return issueStatus; }
    public void setIssueStatus(String issueStatus) { this.issueStatus = issueStatus; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    @Override
    public String toString() {
        return issueId + ";" + bookingId + ";" + customerId + ";" + description + ";" +
                raisedDate + ";" + issueStatus + ";" + assignedTo;
    }
}