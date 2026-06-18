package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DietPlansDto {
    private Long planId;
    private String planName;
    private String message;
}
