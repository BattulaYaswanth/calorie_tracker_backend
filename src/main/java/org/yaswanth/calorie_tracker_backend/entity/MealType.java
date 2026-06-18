package org.yaswanth.calorie_tracker_backend.entity;

public enum MealType {
    Breakfast, Morning_Snack, Lunch, Afternoon_Snack, Dinner, Pre_Workout, Post_Workout;

    // Optional: If your database uses spaces instead of underscores (e.g. "Morning Snack"),
    // you can handle serialization mapping here or use standard strings.
}
