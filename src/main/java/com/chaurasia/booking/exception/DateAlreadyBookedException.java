package com.chaurasia.booking.exception;

public class DateAlreadyBookedException extends RuntimeException {
    public DateAlreadyBookedException() {
        super("Ye date already booked hai.");
    }
}
