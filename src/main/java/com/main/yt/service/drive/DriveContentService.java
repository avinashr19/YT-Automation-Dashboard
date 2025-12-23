package com.main.yt.service.drive;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.FileList;
import com.main.yt.dto.DriveVideoDto;
import com.main.yt.utils.DriveClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DriveContentService {

    private static final JacksonFactory JSON_FACTORY =
            JacksonFactory.getDefaultInstance();
    private static final NetHttpTransport HTTP_TRANSPORT =
            new NetHttpTransport();

    private final GoogleCredential googleCredential;

    @Value("${youtube.client.id}")
    private String clientId;

    @Value("${youtube.client.secret}")
    private String clientSecret;

    @Value("${youtube.refresh.token}")
    private String refreshToken;

    // content folder ID
    @Value("${drive.content.folder}")
    private String contentFolderId;

    @Value("${app.name}")
    private String applicationName;

    public DriveContentService(GoogleCredential googleCredential) {
        this.googleCredential = googleCredential;
    }


    public Optional<DriveVideoDto> getNextVideoFifo() {
        try {

            Drive drive =
                    DriveClientUtil.buildDriveClient(
                            HTTP_TRANSPORT,
                            JSON_FACTORY,
                            googleCredential,
                            applicationName
                    );

            FileList result = drive.files().list()
                    .setQ("'" + contentFolderId + "' in parents and trashed = false")
                    .setFields("files(id,name,size,createdTime)")
                    .setOrderBy("createdTime asc")
                    .setPageSize(1) // FIFO → only need first
                    .execute();

            if (result.getFiles().isEmpty()) {
                return Optional.empty();
            }

            com.google.api.services.drive.model.File f =
                    result.getFiles().get(0);

            DriveVideoDto dto = new DriveVideoDto();
            dto.setFileId(f.getId());
            dto.setName(f.getName());
            dto.setSize(f.getSize() != null ? f.getSize() : 0);
            dto.setCreatedTime(f.getCreatedTime().toStringRfc3339());

            return Optional.of(dto);

        } catch (Exception e) {
            return Optional.empty();
        }
    }


    public List<DriveVideoDto> getNextFiveVideosFifo() {

        try {

            Drive drive =
                    DriveClientUtil.buildDriveClient(
                            HTTP_TRANSPORT,
                            JSON_FACTORY,
                            googleCredential,
                            applicationName
                    );

            FileList result = drive.files().list()
                    .setQ("'" + contentFolderId + "' in parents and trashed = false")
                    .setFields("files(id,name,size,createdTime)")
                    .setOrderBy("createdTime asc")
                    .setPageSize(5)
                    .execute();

            return result.getFiles().stream().map(f -> {
                DriveVideoDto dto = new DriveVideoDto();
                dto.setFileId(f.getId());
                dto.setName(f.getName());
                dto.setSize(f.getSize() != null ? f.getSize() : 0);
                dto.setCreatedTime(f.getCreatedTime().toStringRfc3339());
                return dto;
            }).toList();

        } catch (Exception e) {
            return List.of();
        }
    }

}

