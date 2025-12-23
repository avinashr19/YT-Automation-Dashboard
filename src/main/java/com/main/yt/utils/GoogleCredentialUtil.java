/*
package com.main.yt.utils;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

public final class GoogleCredentialUtil {

    private static final Logger logger =
            LoggerFactory.getLogger(GoogleCredentialUtil.class);

    private GoogleCredentialUtil() {}

    public static GoogleCredential buildCredential(
            HttpTransport transport,
            JsonFactory jsonFactory,
            String clientId,
            String clientSecret,
            String refreshToken
    ) throws IOException {

        Objects.requireNonNull(transport);
        Objects.requireNonNull(jsonFactory);

        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(transport)
                .setJsonFactory(jsonFactory)
                .setClientSecrets(clientId, clientSecret)
                .build();
        logger.info("Google OAuth credential refreshed successfully");

        return credential;
    }
}

*/
