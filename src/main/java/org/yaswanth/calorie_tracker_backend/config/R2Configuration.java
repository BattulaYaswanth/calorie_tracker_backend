package org.yaswanth.calorie_tracker_backend.config;


import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.yaswanth.calorie_tracker_backend.utils.CloudflareR2Client;

@Configuration
public class R2Configuration {

    @Value("${r2.account-id}")
    private String accountId;

    @Value("${r2.access-key}")
    private String accessKey;

    @Value("${r2.secret-key}")
    private String secretKey;


    @Bean
    public CloudflareR2Client cloudflareR2Client() {
        return new CloudflareR2Client(
                new CloudflareR2Client.S3Config(
                        accountId,
                        accessKey,
                        secretKey
                )
        );
    }

    @PostConstruct
    public void init() {

    }
}
