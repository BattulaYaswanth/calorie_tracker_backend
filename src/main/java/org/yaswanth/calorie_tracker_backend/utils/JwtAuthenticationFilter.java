package org.yaswanth.calorie_tracker_backend.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.yaswanth.calorie_tracker_backend.entity.User;
import org.yaswanth.calorie_tracker_backend.repository.UserRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper = new ObjectMapper(); // Used to write JSON to body

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/oauth2/")
                || path.startsWith("/login/")
                || path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/refresh")
                || path.equals("/api/auth/verify-otp")
                || path.equals("/api/auth/resend-otp");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // 1. No token present: let it pass down the security chain
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = authHeader.substring(7);

        // 2. Validate Access Token
        if (!jwtService.isValid(accessToken) || !"access".equals(jwtService.getTokenType(accessToken))) {

            // Access token is invalid/expired. Attempt to look for Refresh Token.
            String refreshHeader = request.getHeader("refreshToken");

            if (refreshHeader != null && refreshHeader.startsWith("Bearer ")) {
                String refreshToken = refreshHeader.substring(7);

                // Validate Refresh Token
                if (jwtService.isValid(refreshToken) && "refresh".equals(jwtService.getTokenType(refreshToken))) {
                    String email = jwtService.extractEmail(refreshToken);
                    User user = userRepository.findByEmail(email);

                    if (user != null) {
                        // Generate the brand new Access Token
                        String newAccessToken = jwtService.generateAccessToken(user.getEmail());

                        // WRITE TO RESPONSE BODY
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 triggers Next.js interceptor
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                        Map<String, String> responseBody = new HashMap<>();
                        responseBody.put("accessToken", newAccessToken);
                        responseBody.put("message", "Token refreshed successfully");

                        objectMapper.writeValue(response.getOutputStream(), responseBody);
                        return; // Stop processing further filters
                    }
                }
            }

            // If refresh token was missing, invalid, or user wasn't found:
            sendCustomError(response, "Session expired. Please log in again.");
            return;
        }

        // 3. Token is perfectly valid: Authenticate request normally
        String email = jwtService.extractEmail(accessToken);
        User user = userRepository.findByEmail(email);

        if (user == null) {
            sendCustomError(response, "User not found");
            return;
        }

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user, null, List.of()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    // Helper to send a clean JSON error response instead of Spring's default HTML page
    private void sendCustomError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("error", "Unauthorized");
        errorBody.put("message", message);

        objectMapper.writeValue(response.getOutputStream(), errorBody);
    }
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByEmail(username);

            if (user == null) {
                throw new UsernameNotFoundException(
                        "User not found: " + username
                );
            }

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .authorities(List.of())
                    .build();
        };
    }
}
