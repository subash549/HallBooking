package com.hallsymphony.model.payment;

public class Payment {
    private String paymentId;
    private String bookingId;
    private double amount;
    private String paymentDate;
    private String paymentMethod; // CASH, CARD, ONLINE
    private String paymentStatus; // PAID, PENDING, FAILED

    public Payment(String paymentId, String bookingId, double amount, String paymentDate,
                   String paymentMethod, String paymentStatus) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public boolean processPayment() {
        // Simulate payment processing
        if (amount > 0) {
            this.paymentStatus = "PAID";
            return true;
        }
        this.paymentStatus = "FAILED";
        return false;
    }

    public boolean validatePayment() {
        return amount > 0 && paymentMethod != null && !paymentMethod.isEmpty();
    }

    public Receipt generateReceipt() {
        return new Receipt(
                "RCP" + System.currentTimeMillis(),
                this,
                java.time.LocalDate.now().toString()
        );
    }

    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    @Override
    public String toString() {
        return paymentId + ";" + bookingId + ";" + amount + ";" + paymentDate + ";" +
                paymentMethod + ";" + paymentStatus;
    }
}