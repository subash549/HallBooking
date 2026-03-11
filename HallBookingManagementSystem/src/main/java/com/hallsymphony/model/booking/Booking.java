package com.hallsymphony.model.booking;

import com.hallsymphony.util.DateTimeUtil;

public class Booking {
    private String bookingId;
    private String customerId;
    private String hallId;
    private String bookingDate;
    private String startTime;
    private String endTime;
    private double totalAmount;
    private String bookingStatus; // CONFIRMED, CANCELLED, COMPLETED
    private String remarks;

    public Booking(String bookingId, String customerId, String hallId, String bookingDate,
                   String startTime, String endTime, double totalAmount, String bookingStatus, String remarks) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.hallId = hallId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
        this.remarks = remarks;
    }

    public int calculateDuration() {
        return DateTimeUtil.calculateHours(startTime, endTime);
    }

    public double calculateTotalAmount(double ratePerHour) {
        int hours = calculateDuration();
        return ratePerHour * hours;
    }

    public void confirmBooking() {
        this.bookingStatus = "CONFIRMED";
    }

    public void cancelBooking() {
        this.bookingStatus = "CANCELLED";
    }

    public boolean isCancellable(String currentDate) {
        return DateTimeUtil.isAtLeastThreeDaysBefore(bookingDate, currentDate);
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getHallId() { return hallId; }
    public void setHallId(String hallId) { this.hallId = hallId; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return bookingId + ";" + customerId + ";" + hallId + ";" + bookingDate + ";" +
                startTime + ";" + endTime + ";" + totalAmount + ";" + bookingStatus + ";" + remarks;
    }
}