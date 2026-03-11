package com.hallsymphony.service;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.util.FileHandler;
import com.hallsymphony.util.IdGenerator;
import com.hallsymphony.util.DateTimeUtil;
import com.hallsymphony.exception.BookingNotAllowedException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookingService {

    private static final String BOOKINGS_FILE = "bookings.txt";
    private HallService hallService = new HallService();

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        List<String> lines = FileHandler.readFromFile(BOOKINGS_FILE);

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 9) {
                Booking booking = new Booking(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], Double.parseDouble(parts[6]),
                        parts[7], parts[8]
                );
                bookings.add(booking);
            }
        }
        return bookings;
    }

    public Booking getBookingById(String bookingId) {
        for (Booking booking : getAllBookings()) {
            if (booking.getBookingId().equals(bookingId)) {
                return booking;
            }
        }
        return null;
    }

    public List<Booking> getBookingsByCustomer(String customerId) {
        return getAllBookings().stream()
                .filter(b -> b.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByHall(String hallId) {
        return getAllBookings().stream()
                .filter(b -> b.getHallId().equals(hallId))
                .collect(Collectors.toList());
    }

    public List<Booking> getUpcomingBookings() {
        String today = java.time.LocalDate.now().toString();
        return getAllBookings().stream()
                .filter(b -> b.getBookingDate().compareTo(today) >= 0)
                .filter(b -> "CONFIRMED".equals(b.getBookingStatus()))
                .collect(Collectors.toList());
    }

    public List<Booking> getPastBookings() {
        String today = java.time.LocalDate.now().toString();
        return getAllBookings().stream()
                .filter(b -> b.getBookingDate().compareTo(today) < 0)
                .collect(Collectors.toList());
    }

    public List<Booking> getCustomerUpcomingBookings(String customerId) {
        String today = java.time.LocalDate.now().toString();
        return getBookingsByCustomer(customerId).stream()
                .filter(b -> b.getBookingDate().compareTo(today) >= 0)
                .filter(b -> "CONFIRMED".equals(b.getBookingStatus()))
                .collect(Collectors.toList());
    }

    public List<Booking> getCustomerPastBookings(String customerId) {
        String today = java.time.LocalDate.now().toString();
        return getBookingsByCustomer(customerId).stream()
                .filter(b -> b.getBookingDate().compareTo(today) < 0)
                .collect(Collectors.toList());
    }

    public boolean createBooking(String customerId, String hallId, String bookingDate,
                                 String startTime, String endTime, String remarks) throws BookingNotAllowedException {

        // Validate booking time (8 AM to 6 PM)
        if (!DateTimeUtil.isWithinOperatingHours(startTime, endTime)) {
            throw new BookingNotAllowedException("Booking must be within operating hours (8:00 AM - 6:00 PM)");
        }

        // Check hall availability
        if (!isHallAvailable(hallId, bookingDate, startTime, endTime)) {
            throw new BookingNotAllowedException("Hall is not available for the selected time slot");
        }

        Hall hall = hallService.getHallById(hallId);
        if (hall == null) {
            throw new BookingNotAllowedException("Hall not found");
        }

        int hours = DateTimeUtil.calculateHours(startTime, endTime);
        double totalAmount = hall.calculateCost(hours);

        String bookingId = IdGenerator.generateBookingId();
        Booking booking = new Booking(bookingId, customerId, hallId, bookingDate,
                startTime, endTime, totalAmount, "CONFIRMED", remarks);

        String bookingData = booking.toString();
        return FileHandler.writeToFile(BOOKINGS_FILE, bookingData, true);
    }

    public boolean cancelBooking(String bookingId, String currentDate) throws BookingNotAllowedException {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new BookingNotAllowedException("Booking not found");
        }

        if (!booking.isCancellable(currentDate)) {
            throw new BookingNotAllowedException("Booking can only be cancelled at least 3 days before the booking date");
        }

        booking.setBookingStatus("CANCELLED");
        return updateBooking(booking);
    }

    private boolean isHallAvailable(String hallId, String bookingDate, String startTime, String endTime) {
        List<Booking> hallBookings = getBookingsByHall(hallId);

        for (Booking booking : hallBookings) {
            if ("CONFIRMED".equals(booking.getBookingStatus()) &&
                    booking.getBookingDate().equals(bookingDate)) {

                // Check for time overlap
                if (!(endTime.compareTo(booking.getStartTime()) <= 0 ||
                        startTime.compareTo(booking.getEndTime()) >= 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean updateBooking(Booking booking) {
        List<String> lines = FileHandler.readFromFile(BOOKINGS_FILE);
        List<String> updatedLines = new ArrayList<>();
        boolean updated = false;

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 1 && parts[0].equals(booking.getBookingId())) {
                updatedLines.add(booking.toString());
                updated = true;
            } else {
                updatedLines.add(line);
            }
        }

        if (updated) {
            return FileHandler.writeToFile(BOOKINGS_FILE, updatedLines, false);
        }
        return false;
    }

    public boolean validateBookingDate(String bookingDate) {
        String today = java.time.LocalDate.now().toString();
        return bookingDate.compareTo(today) >= 0;
    }
}