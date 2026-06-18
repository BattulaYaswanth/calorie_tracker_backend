package org.yaswanth.calorie_tracker_backend.dtos;

import com.google.api.client.json.Json;
import lombok.Data;

import java.util.List;

@Data
public class FoodAnalysis extends Json {
    private String food_name;
    private String estimated_quantity;
    private Integer estimated_calories;
    private Macronutrients macronutrients;
    private String confidence;
    private List<String> assumptions;
}

