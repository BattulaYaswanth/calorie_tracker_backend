package org.yaswanth.calorie_tracker_backend.exception;

public class MealResultNotFound extends RuntimeException {
    public MealResultNotFound(String message) {
        super(message);
    }
}
