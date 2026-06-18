package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DietPlanDto {
    private Long planId;
    private String planName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private int dailyTotalCalories;
    private Map<String, List<MealDto>> weeklyMeals; // Grouped by Day of Week

    // Getters, Setters, Constructors
}
