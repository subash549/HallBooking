package com.hallsymphony.model.user;

public class Scheduler extends Staff {

    public Scheduler(String userId, String fullName, String email, String password,
                     String status, String staffId, String joinedDate) {
        super(userId, fullName, email, password, status, staffId, joinedDate);
    }

    @Override
    public String getUserType() {
        return "STAFF";
    }

    @Override
    public String getRole() {
        return "SCHEDULER";
    }

    @Override
    public String toString() {
        return super.toString() + ";" + getUserType() + ";" + getRole() + ";" + staffId + ";" + joinedDate;
    }
}