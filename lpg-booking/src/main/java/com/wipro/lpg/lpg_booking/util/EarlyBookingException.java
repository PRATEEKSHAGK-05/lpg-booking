package com.wipro.lpg.lpg_booking.util;

public class EarlyBookingException extends Exception {
    public EarlyBookingException() { super(); }
    public EarlyBookingException(String message) { super(message); }

    @Override
    public String toString() {
        return "Booking allowed only after 20 days from the last booking date.";
    }
}
