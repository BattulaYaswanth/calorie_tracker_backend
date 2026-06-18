package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.Data;

@Data
public class ResendOtpDto {
    private String email;
    private String verificationToken;
}
