package org.yaswanth.calorie_tracker_backend.controller;

import com.mailjet.client.errors.MailjetException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yaswanth.calorie_tracker_backend.dtos.*;
import org.yaswanth.calorie_tracker_backend.service.AuthenticationService;
import org.yaswanth.calorie_tracker_backend.service.RedisService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final RedisService redisService;
    @PostMapping("/register")
    public RegisterResponseDto registerController(@RequestBody RegisterDto dto) throws MailjetException {
        return authenticationService.registerService(dto);
    }

    @PostMapping("/login")
    public LoginResponseDto loginController(@RequestBody LoginDto dto) throws MailjetException {
        return authenticationService.loginService(dto);
    }

    @PostMapping("/verify-otp")
    public OtpResponseDto checkOtpController(@RequestBody OtpDto dto){
        return authenticationService.checkOtpService(dto);
    }

    @PostMapping("/resend-otp")
    public  ResendOtpResponseDto resendOtpController(@RequestBody ResendOtpDto dto){
        return authenticationService.resendOtpService(dto);
    }

    @PostMapping("/refresh")
    public RefreshTokenDto refresh(
            @RequestHeader("refreshToken") String refreshToken) {
        return authenticationService.refreshService(refreshToken);
    }

    @GetMapping("/test")
    public String testRedis() {
        redisService.save("name", "yaswanth",20);
        return redisService.get("name");
    }

}
