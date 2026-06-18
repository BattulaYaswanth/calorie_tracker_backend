package org.yaswanth.calorie_tracker_backend.exception;

public class InvalidOtp extends RuntimeException {
    public InvalidOtp(String message) {
        super(message);
    }
}
