package org.yaswanth.calorie_tracker_backend.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.yaswanth.calorie_tracker_backend.entity.DayOfWeek;
import org.yaswanth.calorie_tracker_backend.entity.MealType;

@Getter
@Setter
public class createMealRequestDto {
    @NotNull(message = "Day of week is required")
    private DayOfWeek dayOfWeek;      // Matches your Java Enum

    @NotNull(message = "Meal type is required")
    private MealType mealType;        // Matches your Java Enum

    private int targetCalories;
    private int targetProteinG;
    private int targetCarbsG;
    private int targetFatsG;
    private String suggestedFoods;
}
