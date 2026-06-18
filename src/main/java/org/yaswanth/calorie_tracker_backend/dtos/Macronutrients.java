package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.Data;

@Data
public class Macronutrients {
    private Integer protein_g;
    private Integer carbohydrates_g;
    private Integer fat_g;
    private Integer fiber_g;
    private Integer sugar_g;
}
