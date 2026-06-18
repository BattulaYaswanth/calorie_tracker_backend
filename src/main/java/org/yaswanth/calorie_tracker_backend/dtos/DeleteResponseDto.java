package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DeleteResponseDto {
    private String message;
    private int status_code;
}
