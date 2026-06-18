package org.yaswanth.calorie_tracker_backend.utils;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LabelResult {
    private String label;
    private float confidence;
}