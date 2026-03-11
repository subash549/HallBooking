package com.hallsymphony.service;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.payment.Payment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private BookingService bookingService = new BookingService();
    private PaymentService paymentService = new PaymentService();

    public double calculateWeeklySales() {
        LocalDate now = LocalDate.now();
        LocalDate weekAgo = now.minusDays(7);

        return calculateSalesForPeriod(weekAgo.toString(), now.toString());
    }

    public double calculateMonthlySales() {
        LocalDate now = LocalDate.now();
        LocalDate monthAgo = now.minusMonths(1);

        return calculateSalesForPeriod(monthAgo.toString(), now.toString());
    }

    public double calculateYearlySales() {
        LocalDate now = LocalDate.now();
        LocalDate yearAgo = now.minusYears(1);

        return calculateSalesForPeriod(yearAgo.toString(), now.toString());
    }

    private double calculateSalesForPeriod(String startDate, String endDate) {
        List<Booking> bookings = bookingService.getAllBookings().stream()
                .filter(b -> "CONFIRMED".equals(b.getBookingStatus()) || "COMPLETED".equals(b.getBookingStatus()))
                .filter(b -> b.getBookingDate().compareTo(startDate) >= 0)
                .filter(b -> b.getBookingDate().compareTo(endDate) <= 0)
                .collect(Collectors.toList());

        return bookings.stream()
                .mapToDouble(Booking::getTotalAmount)
                .sum();
    }

    public Map<String, Double> getSalesByHallType(String period) {
        Map<String, Double> salesByHall = new HashMap<>();
        salesByHall.put("AUDITORIUM", 0.0);
        salesByHall.put("BANQUET", 0.0);
        salesByHall.put("MEETING", 0.0);

        List<Booking> bookings = getBookingsForPeriod(period);
        HallService hallService = new HallService();

        for (Booking booking : bookings) {
            String hallId = booking.getHallId();
            var hall = hallService.getHallById(hallId);
            if (hall != null) {
                String hallType = hall.getHallType();
                salesByHall.put(hallType, salesByHall.get(hallType) + booking.getTotalAmount());
            }
        }

        return salesByHall;
    }

    private List<Booking> getBookingsForPeriod(String period) {
        LocalDate now = LocalDate.now();
        LocalDate startDate;

        switch (period.toLowerCase()) {
            case "weekly":
                startDate = now.minusDays(7);
                break;
            case "monthly":
                startDate = now.minusMonths(1);
                break;
            case "yearly":
                startDate = now.minusYears(1);
                break;
            default:
                startDate = now.minusDays(7);
        }

        return bookingService.getAllBookings().stream()
                .filter(b -> "CONFIRMED".equals(b.getBookingStatus()) || "COMPLETED".equals(b.getBookingStatus()))
                .filter(b -> b.getBookingDate().compareTo(startDate.toString()) >= 0)
                .filter(b -> b.getBookingDate().compareTo(now.toString()) <= 0)
                .collect(Collectors.toList());
    }

    public int getTotalBookingsCount(String period) {
        return getBookingsForPeriod(period).size();
    }

    public double getAverageBookingValue(String period) {
        List<Booking> bookings = getBookingsForPeriod(period);
        if (bookings.isEmpty()) {
            return 0;
        }

        double total = bookings.stream().mapToDouble(Booking::getTotalAmount).sum();
        return total / bookings.size();
    }
}