package com.hallsymphony.model.user;

public abstract class Staff extends User {
    protected String staffId;
    protected String joinedDate;

    public Staff(String userId, String fullName, String email, String password,
                 String status, String staffId, String joinedDate) {
        super(userId, fullName, email, password, status);
        this.staffId = staffId;
        this.joinedDate = joinedDate;
    }

    public abstract String getRole();

    public void viewDashboard() {
        // Common dashboard viewing logic
    }

    // Getters and Setters
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getJoinedDate() { return joinedDate; }
    public void setJoinedDate(String joinedDate) { this.joinedDate = joinedDate; }
}