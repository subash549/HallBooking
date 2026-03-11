package com.hallsymphony.util;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {

    private static AtomicLong userCounter = new AtomicLong(System.currentTimeMillis());
    private static AtomicLong hallCounter = new AtomicLong(System.currentTimeMillis());
    private static AtomicLong bookingCounter = new AtomicLong(System.currentTimeMillis());
    private static AtomicLong paymentCounter = new AtomicLong(System.currentTimeMillis());
    private static AtomicLong issueCounter = new AtomicLong(System.currentTimeMillis());
    private static AtomicLong taskCounter = new AtomicLong(System.currentTimeMillis());

    public static String generateUserId() {
        return "USR" + userCounter.incrementAndGet();
    }

    public static String generateHallId() {
        return "HAL" + hallCounter.incrementAndGet();
    }

    public static String generateBookingId() {
        return "BOK" + bookingCounter.incrementAndGet();
    }

    public static String generatePaymentId() {
        return "PAY" + paymentCounter.incrementAndGet();
    }

    public static String generateIssueId() {
        return "ISS" + issueCounter.incrementAndGet();
    }

    public static String generateTaskId() {
        return "TSK" + taskCounter.incrementAndGet();
    }

    public static String generateNumericId(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }
}