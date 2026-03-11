package com.hallsymphony.controller;

import com.hallsymphony.model.user.*;
import com.hallsymphony.service.UserService;
import com.hallsymphony.exception.InvalidLoginException;

public class LoginController {

    private UserService userService;

    public LoginController() {
        this.userService = new UserService();
    }

    public User handleLogin(String email, String password) throws InvalidLoginException {
        return userService.authenticateUser(email, password);
    }

    public String redirectUserByRole(User user) {
        if (user instanceof Customer) {
            return "CUSTOMER_DASHBOARD";
        } else if (user instanceof Scheduler) {
            return "SCHEDULER_DASHBOARD";
        } else if (user instanceof Administrator) {
            return "ADMIN_DASHBOARD";
        } else if (user instanceof Manager) {
            return "MANAGER_DASHBOARD";
        } else {
            return "LOGIN";
        }
    }
}