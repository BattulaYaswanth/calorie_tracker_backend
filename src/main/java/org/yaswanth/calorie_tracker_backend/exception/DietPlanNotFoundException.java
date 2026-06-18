package org.yaswanth.calorie_tracker_backend.exception;

public class DietPlanNotFoundException extends RuntimeException {
    public DietPlanNotFoundException(String message) {
        super(message);
    }
}
