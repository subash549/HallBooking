package com.hallsymphony.service;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.payment.Payment;
import com.hallsymphony.model.payment.Receipt;
import com.hallsymphony.util.FileHandler;
import com.hallsymphony.util.IdGenerator;
import com.hallsymphony.exception.PaymentFailedException;

import java.util.ArrayList;
import java.util.List;

public class PaymentService {

    private static final String PAYMENTS_FILE = "payments.txt";

    public Payment processPayment(String bookingId, double amount, String paymentMethod) throws PaymentFailedException {
        if (amount <= 0) {
            throw new PaymentFailedException("Invalid payment amount");
        }

        String paymentId = IdGenerator.generatePaymentId();
        String paymentDate = java.time.LocalDateTime.now().toString();

        Payment payment = new Payment(paymentId, bookingId, amount, paymentDate, paymentMethod, "PENDING");

        // Simulate payment processing
        boolean success = payment.processPayment();

        if (!success) {
            throw new PaymentFailedException("Payment processing failed");
        }

        // Save payment
        String paymentData = payment.toString();
        FileHandler.writeToFile(PAYMENTS_FILE, paymentData, true);

        return payment;
    }

    public Receipt generateReceipt(Payment payment) {
        Receipt receipt = payment.generateReceipt();
        // Save receipt if needed
        return receipt;
    }

    public List<Payment> getPaymentsByBooking(String bookingId) {
        List<Payment> payments = new ArrayList<>();
        List<String> lines = FileHandler.readFromFile(PAYMENTS_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 6 && parts[1].equals(bookingId)) {
                Payment payment = new Payment(
                        parts[0], parts[1], Double.parseDouble(parts[2]),
                        parts[3], parts[4], parts[5]
                );
                payments.add(payment);
            }
        }
        return payments;
    }

    public Payment getPaymentById(String paymentId) {
        List<String> lines = FileHandler.readFromFile(PAYMENTS_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 6 && parts[0].equals(paymentId)) {
                return new Payment(
                        parts[0], parts[1], Double.parseDouble(parts[2]),
                        parts[3], parts[4], parts[5]
                );
            }
        }
        return null;
    }

    public boolean validatePayment(Payment payment) {
        return payment.validatePayment();
    }
}