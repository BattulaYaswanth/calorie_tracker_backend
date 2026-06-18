package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.Data;

@Data
public class OtpDto {
    private String email;
    private String verificationToken;
    private int otp;
}
