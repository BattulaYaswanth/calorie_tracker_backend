package org.yaswanth.calorie_tracker_backend.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class RequestLoggingFilter implements Filter {

    // Bind loggers to the specific names we defined in logback-spring.xml
    private static final Logger successLogger = LoggerFactory.getLogger("SuccessLogger");
    private static final Logger errorLogger = LoggerFactory.getLogger("ErrorLogger");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Capture request details before it executes
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String clientIp = httpRequest.getRemoteAddr();

        try {
            // Let the request proceed to the Controller
            chain.doFilter(request, response);
        } finally {
            // After execution, check the HTTP status code
            int status = httpResponse.getStatus();
            String logMessage = String.format("IP: %s | Method: %s | URI: %s | Status: %d", clientIp, method, uri, status);

            // Route to the appropriate file based on the status code
            if (status >= 400) {
                errorLogger.error(logMessage);
            } else {
                successLogger.info(logMessage);
            }
        }
    }
}
