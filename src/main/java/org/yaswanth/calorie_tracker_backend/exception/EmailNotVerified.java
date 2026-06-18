package org.yaswanth.calorie_tracker_backend.exception;

public class EmailNotVerified extends RuntimeException {
    public EmailNotVerified(String message) {
        super(message);
    }
}
