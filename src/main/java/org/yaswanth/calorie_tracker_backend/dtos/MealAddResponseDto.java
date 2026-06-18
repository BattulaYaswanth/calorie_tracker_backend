package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
public class MealAddResponseDto {
    private String name;
    private String description;
    private String imageUrl;
    private String userInputQuantity;
    private int estimatedCalories;
    private LocalDateTime loggedAt;

    // Maps the JSON field to a structured object or generic map
    private Map<String, Object> llmFoodAnalysis;
    private String message;
}
