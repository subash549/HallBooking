package com.hallsymphony.controller;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.model.user.Scheduler;
import com.hallsymphony.model.user.Staff;
import com.hallsymphony.model.user.User;
import com.hallsymphony.service.BookingService;
import com.hallsymphony.service.UserService;

import java.util.List;

public class AdminController {

    private UserService userService;
    private BookingService bookingService;

    public AdminController() {
        this.userService = new UserService();
        this.bookingService = new BookingService();
    }

    // Scheduler Staff Management
    public List<Scheduler> getAllSchedulers() {
        return userService.getAllSchedulers();
    }

    public boolean addScheduler(String fullName, String email, String password, String joinedDate) {
        return userService.addScheduler(fullName, email, password, joinedDate);
    }

    public boolean updateScheduler(Scheduler scheduler) {
        return userService.updateUser(scheduler);
    }

    public boolean deleteScheduler(String schedulerId) {
        return userService.deleteUser(schedulerId);
    }

    // User Management
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    public List<Customer> getAllCustomers() {
        return userService.getAllCustomers();
    }

    public boolean blockUser(String userId) {
        return userService.blockUser(userId);
    }

    public boolean deleteUser(String userId) {
        return userService.deleteUser(userId);
    }

    // Booking Management
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    public List<Booking> getUpcomingBookings() {
        return bookingService.getUpcomingBookings();
    }

    public List<Booking> getPastBookings() {
        return bookingService.getPastBookings();
    }

    public List<Booking> filterBookingsByCustomer(String customerId) {
        return bookingService.getBookingsByCustomer(customerId);
    }
}