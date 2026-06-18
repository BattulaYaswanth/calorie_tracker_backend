package org.yaswanth.calorie_tracker_backend.exception;

public class InvalidFoodItem extends RuntimeException {
    public InvalidFoodItem(String message) {
        super(message);
    }
}
