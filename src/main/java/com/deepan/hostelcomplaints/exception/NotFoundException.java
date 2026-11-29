package com.deepan.hostelcomplaints.exception;

/** Thrown when something does not exist. Turned into HTTP 404 by GlobalExceptionHandler. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
