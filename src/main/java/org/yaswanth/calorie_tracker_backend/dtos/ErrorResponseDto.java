package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.Data;

@Data
public class ErrorResponseDto {
    private String message;
    private int status_code;
}
