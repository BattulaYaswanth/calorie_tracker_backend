package org.yaswanth.calorie_tracker_backend.dtos;

import java.time.LocalDate;

public interface CalorieSummaryDto {
    LocalDate getDate();
    Long getCalories();
}