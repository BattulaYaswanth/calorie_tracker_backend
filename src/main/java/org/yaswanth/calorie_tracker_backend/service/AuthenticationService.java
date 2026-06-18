package org.yaswanth.calorie_tracker_backend.service;

import com.mailjet.client.errors.MailjetException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.yaswanth.calorie_tracker_backend.dtos.*;
import org.yaswanth.calorie_tracker_backend.entity.User;
import org.yaswanth.calorie_tracker_backend.entity.UserCredentials;
import org.yaswanth.calorie_tracker_backend.exception.*;
import org.yaswanth.calorie_tracker_backend.repository.UserRepository;
import org.yaswanth.calorie_tracker_backend.utils.EmailUtility;
import org.yaswanth.calorie_tracker_backend.utils.JwtService;
import org.yaswanth.calorie_tracker_backend.utils.OtpGenerator;


@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailJetEmailService mailJetEmailService;
    private final ResendEmailService resendEmailService;
    private final RedisService redisService;
    private final JwtService jwtService;

    public RegisterResponseDto registerService(RegisterDto dto) throws MailjetException {
        User userExists = getUser(dto.getEmail());
        if (userExists != null) {
            throw new UserAlreadyExists("Email already exists");
        }
        if (!EmailUtility.isValidEmail(dto.getEmail())) {
            throw new InvalidCredentials("Invalid email address");
        }
        if (dto.getPassword().length() < 6) {
            throw new InvalidCredentials("Password must be at least 6 characters long");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new InvalidCredentials("Passwords do not match");
        }
        // Create user
        User user = User.builder()
                .email(dto.getEmail())
                .build();
        // Create credentials
        UserCredentials credentials = UserCredentials.builder()
                .user(user)
                .passwordHash(
                        passwordEncoder.encode(dto.getPassword())
                )
                .build();
        // Connect both sides
        user.setCredentials(credentials);
        // Save both
        User savedUser = userRepository.save(user);
        int otp = OtpGenerator.generateSecureIntOtp();
        String template = EmailUtility.emailTemplate(otp);
        mailJetEmailService.sendEmail(template,savedUser.getEmail());
        String redisKey = "otp:" + savedUser.getEmail();
        redisService.save(redisKey, String.valueOf(otp), 5);
        String verification_token= jwtService.generateVerificationToken(savedUser.getEmail());
        return new RegisterResponseDto(
                savedUser.getId(),
                savedUser.getEmail(),
                verification_token,
                "User registered successfully. Please check your email for verification link."
        );
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email);
    }

    public LoginResponseDto loginService(LoginDto dto) throws MailjetException {
        User user = getUser(dto.getEmail());
        if (user == null) {
            throw new InvalidCredentials("Email or password is incorrect");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getCredentials().getPasswordHash())) {
            throw new InvalidCredentials("Email or password is incorrect");
        }
        if(!user.isVerified()) {
            if(redisService.get(user.getEmail()+"verification") == null) {
                int otp = OtpGenerator.generateSecureIntOtp();
                String template = EmailUtility.emailTemplate(otp);
                mailJetEmailService.sendEmail(template,user.getEmail());
                String redisKey = "otp:" + user.getEmail();
                redisService.save(redisKey, String.valueOf(otp), 5);
            }
            String verificationToken = jwtService.generateVerificationToken(user.getEmail());
            return new LoginResponseDto(user.getEmail(), null, null, verificationToken,"PENDING_VERIFICATION");
        }
        String access_token = jwtService.generateAccessToken(user.getEmail());
        String refresh_token = jwtService.generateRefreshToken(user.getEmail());
        return new LoginResponseDto(user.getEmail(),
                access_token,
                refresh_token,
                null,
                "User logged in successfully");
    }

    public OtpResponseDto checkOtpService(OtpDto dto){
        extracted(dto.getVerificationToken());
        String redisKey = "otp:" + dto.getEmail();
        String otp = redisService.get(redisKey);
        if (otp == null) {
            throw new InvalidOtp("OTP expired or not found");
        }
        if (!otp.equals(Integer.toString(dto.getOtp()))) {
            throw new InvalidOtp("Invalid OTP");
        }
        // 2. FIX: Delete using the exact same key string
        redisService.delete(redisKey);

        User user = userRepository.findByEmail(dto.getEmail());
        user.setVerified(true);
        userRepository.save(user);

        return new OtpResponseDto(dto.getEmail(), "Email verified successfully");
    }

    public ResendOtpResponseDto resendOtpService(ResendOtpDto dto) {
        // 1. Establish the standardized Redis Key structural string
        String redisKey = "otp:" + dto.getEmail();
        String existingOtp = redisService.get(redisKey);
        // This safety block will now accurately trigger and catch spam requests
        if (existingOtp != null) {
            throw new InvalidOtp("OTP already sent. Please check your inbox or wait before retrying.");
        }
        if (userRepository.findByEmail(dto.getEmail()) == null) {
            throw new InvalidCredentials("Email not found");
        }
        // Generate new OTP payload
        int otp = OtpGenerator.generateSecureIntOtp();
        String template = EmailUtility.emailTemplate(otp);
        resendEmailService.sendEmail(template, dto.getEmail());
        // 2. FIX: Save using 'redisKey' instead of appending "verification" text directly
        redisService.save(redisKey, String.valueOf(otp), 5);
        String verificationToken = jwtService.generateVerificationToken(dto.getEmail());
        return new ResendOtpResponseDto(dto.getEmail(), "OTP sent successfully", verificationToken);
    }

    public RefreshTokenDto refreshService(String refreshToken) {
        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            throw new InvalidCredentials("Invalid refresh token");
        }
        String token = refreshToken.substring(7);
        if (!jwtService.isValid(token)
                || !"refresh".equals(jwtService.getTokenType(token))) {
            throw new InvalidCredentials("Invalid refresh token");
        }
        String email = jwtService.extractEmail(token);
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        String accessToken =
                jwtService.generateAccessToken(email);
        return new RefreshTokenDto(
                accessToken,
                email,
                "Access token refreshed successfully"
        );
    }

    private void extracted(String dto) {
        if (!jwtService.isValid(dto)) {
            throw new InvalidVerificationToken("Invalid verification token");
        }
    }

}
