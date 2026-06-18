package org.yaswanth.calorie_tracker_backend.service;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ResendEmailService {

    private final Resend resendClient;

    // 1. Inject the key via constructor and initialize the client once
    public ResendEmailService(@Value("${resend}") String apiKey) {
        this.resendClient = new Resend(apiKey);
    }

    public void sendEmail(String template, String to) {
        System.out.println("Sending email to: " + to);

        CreateEmailOptions params = CreateEmailOptions.builder()
                .from("Acme <onboarding@resend.dev>") // See note below about this email
                .to(to)
                .subject("verification email!")
                .html(template)
                .build();

        try {
            // 2. Use the single instance of the client
            CreateEmailResponse data = resendClient.emails().send(params);
            System.out.println("Email sent successfully with ID: " + data.getId());
        } catch (ResendException e) {
            // 3. Better error logging
            System.err.println("Failed to send email via Resend: " + e.getMessage());
        }
    }
}
