package com.hallsymphony.controller;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.payment.Payment;
import com.hallsymphony.model.payment.Receipt;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.model.user.User;
import com.hallsymphony.service.*;
import com.hallsymphony.exception.BookingNotAllowedException;
import com.hallsymphony.exception.PaymentFailedException;

import java.util.List;

public class CustomerController {

    private UserService userService;
    private HallService hallService;
    private BookingService bookingService;
    private PaymentService paymentService;
    private IssueService issueService;

    public CustomerController() {
        this.userService = new UserService();
        this.hallService = new HallService();
        this.bookingService = new BookingService();
        this.paymentService = new PaymentService();
        this.issueService = new IssueService();
    }

    public List<Hall> getAvailableHalls() {
        return hallService.getAvailableHalls();
    }

    public Booking createBooking(String customerId, String hallId, String bookingDate,
                                 String startTime, String endTime, String remarks) throws BookingNotAllowedException {
        boolean success = bookingService.createBooking(customerId, hallId, bookingDate,
                startTime, endTime, remarks);
        if (success) {
            List<Booking> customerBookings = bookingService.getBookingsByCustomer(customerId);
            if (!customerBookings.isEmpty()) {
                return customerBookings.get(customerBookings.size() - 1);
            }
        }
        return null;
    }

    public Payment processPayment(String bookingId, double amount, String paymentMethod) throws PaymentFailedException {
        return paymentService.processPayment(bookingId, amount, paymentMethod);
    }

    public Receipt generateReceipt(Payment payment) {
        return paymentService.generateReceipt(payment);
    }

    public List<Booking> getCustomerUpcomingBookings(String customerId) {
        return bookingService.getCustomerUpcomingBookings(customerId);
    }

    public List<Booking> getCustomerPastBookings(String customerId) {
        return bookingService.getCustomerPastBookings(customerId);
    }

    public boolean cancelBooking(String bookingId) throws BookingNotAllowedException {
        String currentDate = java.time.LocalDate.now().toString();
        return bookingService.cancelBooking(bookingId, currentDate);
    }

    public Issue raiseIssue(String bookingId, String customerId, String description) {
        return issueService.createIssue(bookingId, customerId, description);
    }

    public Customer getCustomerProfile(String customerId) {
        User user = userService.getUserById(customerId);

        if (user instanceof Customer) {
            return (Customer) user;
        }
        return null;
    }

    public boolean updateCustomerProfile(Customer customer) {
        return userService.updateUser(customer);
    }
}