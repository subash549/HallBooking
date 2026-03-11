package com.hallsymphony.model.user;

import com.hallsymphony.util.ValidationUtil;

public abstract class User {
    protected String userId;
    protected String fullName;
    protected String email;
    protected String password;
    protected String status; // ACTIVE, BLOCKED

    public User(String userId, String fullName, String email, String password, String status) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.status = status;
    }

    // Abstract methods
    public abstract String getUserType();

    // Concrete methods
    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password) && "ACTIVE".equals(this.status);
    }

    public void logout() {
        // Logout logic
        System.out.println("User " + fullName + " logged out");
    }

    public void updateProfile(String fullName, String email, String password) {
        if (ValidationUtil.isValidEmail(email)) {
            this.fullName = fullName;
            this.email = email;
            if (password != null && !password.isEmpty()) {
                this.password = password;
            }
        }
    }

    public boolean validateCredentials() {
        return ValidationUtil.isValidEmail(email) && password != null && !password.isEmpty();
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (ValidationUtil.isValidEmail(email)) {
            this.email = email;
        }
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return userId + ";" + fullName + ";" + email + ";" + password + ";" + status;
    }
}