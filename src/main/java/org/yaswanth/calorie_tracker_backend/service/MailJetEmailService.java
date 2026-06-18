package org.yaswanth.calorie_tracker_backend.service;

import com.mailjet.client.ClientOptions;
import com.mailjet.client.MailjetClient;
import com.mailjet.client.errors.MailjetException;
import com.mailjet.client.transactional.*;
import org.springframework.beans.factory.annotation.Value;

import com.mailjet.client.transactional.SendContact;
import com.mailjet.client.transactional.SendEmailsRequest;
import com.mailjet.client.transactional.TransactionalEmail;
import org.springframework.stereotype.Service;

@Service // 1. Tells Spring to manage this class and enable dependency injection
public class MailJetEmailService {

    private final MailjetClient client;

    // 2. Inject values directly into the constructor and build the client here
    public MailJetEmailService(@Value("${mj.api-key}") String apiKey,
                               @Value("${mj.secret-key}") String apiSecretKey) {

        ClientOptions options = ClientOptions.builder()
                .apiKey(apiKey)
                .apiSecretKey(apiSecretKey)
                .build();

        this.client = new MailjetClient(options);
    }

    public void sendEmail(String template, String toEmail) throws MailjetException {
        TransactionalEmail message1 = TransactionalEmail
                .builder()
                .from(new SendContact("yaswanthbattula987@gmail.com", "Calorie Tracker"))
                .to(new SendContact(toEmail, "Valued User"))
                .htmlPart(template)
                .subject("Email Verification")
                .build();

        SendEmailsRequest request = SendEmailsRequest
                .builder()
                .message(message1)
                .build();

        try {
            // Attempt to send the email
            request.sendWith(client);
        } catch (MailjetException e) {
            // Catch the Mailjet error and throw your custom message instead
            throw new MailjetException("Failed to send verification email to " + toEmail + ". Please try again later.",e);
        }
    }
}
