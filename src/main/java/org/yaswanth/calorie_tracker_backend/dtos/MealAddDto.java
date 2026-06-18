package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;


@Data
public class MealAddDto {
    private MultipartFile file;
    private String quantity;
    private String name;
    private String description;
}
