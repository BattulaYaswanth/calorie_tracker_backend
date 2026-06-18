package org.yaswanth.calorie_tracker_backend.config;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.cloud.vision.v1.ImageAnnotatorSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

@Configuration
public class VisionConfig {

    @Value("${GCP_ENCODED_KEY}")
    private String encodedKey;

    @Bean
    @Lazy
    public ImageAnnotatorClient imageAnnotatorClient() throws IOException {
        if (encodedKey == null || encodedKey.isEmpty()) {
            throw new IllegalArgumentException("GCP_ENCODED_KEY environment variable is missing or empty!");
        }

        // 1. Clean the string intensely of any Docker/OS wrapper artifacts
        String cleanKey = encodedKey.trim()
                .replaceAll("\\s+", "")          // Removes all hidden spaces, tabs, newlines
                .replaceAll("^[\"']|[\"']$", ""); // Removes leading/trailing single or double quotes

        try {
            // 2. Decode using standard Base64
            byte[] decodedJsonBytes = Base64.getDecoder().decode(cleanKey);

            // 3. Initialize credentials safely from memory
            GoogleCredentials credentials = GoogleCredentials.fromStream(new ByteArrayInputStream(decodedJsonBytes));

            ImageAnnotatorSettings settings = ImageAnnotatorSettings.newBuilder()
                    .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
                    .build();

            return ImageAnnotatorClient.create(settings);

        } catch (IllegalArgumentException e) {
            throw new IOException("Failed to decode Base64 string. The key string might still be malformed. Error: " + e.getMessage(), e);
        }
    }
}