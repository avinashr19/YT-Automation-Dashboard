package com.main.yt.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GoogleOAuthConfig {

    private static final JacksonFactory JSON_FACTORY =
            JacksonFactory.getDefaultInstance();

    private static final NetHttpTransport HTTP_TRANSPORT =
            new NetHttpTransport();

    @Value("${youtube.client.id}")
    private String clientId;

    @Value("${youtube.client.secret}")
    private String clientSecret;

    @Value("${youtube.refresh.token}")
    private String refreshToken;

    @Bean
    public GoogleCredential googleCredential() throws IOException {

        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(HTTP_TRANSPORT)
                .setJsonFactory(JSON_FACTORY)
                .setClientSecrets(clientId, clientSecret)
                .build()
                .setRefreshToken(refreshToken);

        // ❌ NO manual refresh
        return credential;
    }
}

