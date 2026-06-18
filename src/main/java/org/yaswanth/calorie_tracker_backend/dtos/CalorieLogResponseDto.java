package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.yaswanth.calorie_tracker_backend.entity.CalorieLogs;

import java.util.List;

@Data
@AllArgsConstructor
public class CalorieLogResponseDto {
    private List<CalorieLogs> calorieLogs;
}
