package com.main.yt.utils;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.drive.Drive;

public final class DriveClientUtil {

    private DriveClientUtil() {}

    public static Drive buildDriveClient(
            HttpTransport transport,
            JsonFactory jsonFactory,
            com.google.api.client.googleapis.auth.oauth2.GoogleCredential credential,
            String applicationName
    ) {
        return new Drive.Builder(transport, jsonFactory, credential)
                .setApplicationName(applicationName)
                .build();
    }
}

