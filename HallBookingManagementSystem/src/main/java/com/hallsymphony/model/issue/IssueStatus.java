package com.hallsymphony.model.issue;

public enum IssueStatus {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    DONE("Done"),
    CLOSED("Closed"),
    CANCELLED("Cancelled");

    private final String displayName;

    IssueStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static IssueStatus fromString(String text) {
        for (IssueStatus status : IssueStatus.values()) {
            if (status.displayName.equalsIgnoreCase(text) || status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        return OPEN;
    }
}