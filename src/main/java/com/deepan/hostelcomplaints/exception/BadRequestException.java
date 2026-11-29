package com.deepan.hostelcomplaints.exception;

/** Thrown when the request breaks a business rule. Turned into HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
