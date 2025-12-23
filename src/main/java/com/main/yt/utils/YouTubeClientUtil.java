package com.main.yt.utils;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.youtube.YouTube;

public final class YouTubeClientUtil {

    private YouTubeClientUtil() {}

    public static YouTube buildYouTubeClient(
            HttpTransport transport,
            JsonFactory jsonFactory,
            com.google.api.client.googleapis.auth.oauth2.GoogleCredential credential,
            String applicationName
    ) {
        return new YouTube.Builder(transport, jsonFactory, credential)
                .setApplicationName(applicationName)
                .build();
    }
}

