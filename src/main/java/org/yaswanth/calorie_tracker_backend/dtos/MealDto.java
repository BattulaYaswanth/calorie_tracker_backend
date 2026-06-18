package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MealDto {
    private Long mealId;
    private String mealType;
    private int targetCalories;
    private int targetProtein;
    private int targetCarbs;
    private int targetFats;
    private String suggestedFoods;

    // Getters, Setters, Constructors
}
