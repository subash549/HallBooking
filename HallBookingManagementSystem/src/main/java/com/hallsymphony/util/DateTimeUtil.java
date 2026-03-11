package com.hallsymphony.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateTimeUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static final LocalTime OPENING_TIME = LocalTime.of(8, 0);
    public static final LocalTime CLOSING_TIME = LocalTime.of(18, 0);

    public static int calculateHours(String startTime, String endTime) {
        LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);

        return (int) ChronoUnit.HOURS.between(start, end);
    }

    public static boolean isWithinOperatingHours(String startTime, String endTime) {
        LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);

        return !start.isBefore(OPENING_TIME) && !end.isAfter(CLOSING_TIME) && start.isBefore(end);
    }

    public static boolean isAtLeastThreeDaysBefore(String bookingDate, String currentDate) {
        LocalDate booking = LocalDate.parse(bookingDate, DATE_FORMATTER);
        LocalDate current = LocalDate.parse(currentDate, DATE_FORMATTER);

        return ChronoUnit.DAYS.between(current, booking) >= 3;
    }

    public static String getCurrentDate() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    public static String getCurrentTime() {
        return LocalTime.now().format(TIME_FORMATTER);
    }
}