package com.deepan.hostelcomplaints.exception;

/** Thrown when a logged-in user tries to see something that isn't theirs. Turned into HTTP 403. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
