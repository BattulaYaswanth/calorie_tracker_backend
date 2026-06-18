package org.yaswanth.calorie_tracker_backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {
    private String email;
    private String accessToken;
    private String refreshToken;
    private String verificationToken;
    private String message;
}
