package com.main.yt.service.youtube;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.media.MediaHttpUploader;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.FileList;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.Video;
import com.google.api.services.youtube.model.VideoSnippet;
import com.google.api.services.youtube.model.VideoStatus;
import com.main.yt.entities.youtube.UploadJob;
import com.main.yt.repository.youtube.UploadJobRepository;
import com.main.yt.utils.DriveClientUtil;
import com.main.yt.utils.YouTubeClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class DriveYoutubeUploadService {

    private static final Logger logger =
            LoggerFactory.getLogger(DriveYoutubeUploadService.class);

    private static final JacksonFactory JSON_FACTORY =
            JacksonFactory.getDefaultInstance();
    private static final NetHttpTransport HTTP_TRANSPORT =
            new NetHttpTransport();

    private final SchedulerStatusService schedulerStatusService;
    private final UploadJobRepository repo;
    private final GoogleCredential googleCredential;

    @Value("${youtube.client.id}")
    private String clientId;

    @Value("${youtube.client.secret}")
    private String clientSecret;

    @Value("${youtube.refresh.token}")
    private String refreshToken;

    @Value("${drive.content.folder}")
    private String contentFolderId;

    @Value("${drive.posted.folder}")
    private String postedFolderId;

    @Value("${app.name}")
    private String applicationName;

    @Value("${video.title}")
    private String title;

    @Value("${video.desc}")
    private String description;

    @Value("${video.tags}")
    private String tagsCsv;

    public DriveYoutubeUploadService(
            SchedulerStatusService schedulerStatusService,
            UploadJobRepository repo, GoogleCredential googleCredential) {
        this.schedulerStatusService = schedulerStatusService;
        this.repo = repo;
        this.googleCredential = googleCredential;
    }

    public void runUploader() throws Exception {

        logger.info("=== Starting Drive -> YouTube Upload Task ===");

        UploadJob job = new UploadJob();
        job.setStartedAt(LocalDateTime.now());
        job.setRunBy("SCHEDULER");
        job.setHost(InetAddress.getLocalHost().getHostName());

        if (!validateConfig()) {
            logger.error("Missing required configuration. Exiting...");
            return;
        }

        try {

            Drive drive =
                    DriveClientUtil.buildDriveClient(
                            HTTP_TRANSPORT,
                            JSON_FACTORY,
                            googleCredential,
                            applicationName
                    );

            // ===== PICK VIDEO =====
            com.google.api.services.drive.model.File selectedFile =
                    pickRandomVideo(drive);

            job.setFileId(selectedFile != null ? selectedFile.getId() : null);
            job.setFileName(selectedFile != null ? selectedFile.getName() : null);

            if (selectedFile == null) {
                return;
            }

            // ===== DOWNLOAD =====
            File localFile = downloadFile(drive, selectedFile);

            // ===== UPLOAD =====
            boolean uploadSuccess =
                    uploadToYouTube(googleCredential, localFile, job);

            if (uploadSuccess) {
                moveFileToPostedFolder(drive, selectedFile);
                job.setStatus(UploadJob.Status.SUCCESS);
            } else {
                job.setStatus(UploadJob.Status.FAILED);
            }

            cleanupLocalFile(localFile);

        } catch (Exception e) {
            logger.error("Unexpected error in upload task", e);
            job.setErrorMessage(e.getMessage());
            job.setStatus(UploadJob.Status.FAILED);
        }

        job.setEndedAt(LocalDateTime.now());
        repo.save(job);

        logger.info("=== Task Completed ===");
    }

    private boolean validateConfig() {
        return clientId != null
                && clientSecret != null
                && refreshToken != null
                && contentFolderId != null
                && postedFolderId != null
                && applicationName != null;
    }

    // ================= DRIVE LOGIC =================

    private com.google.api.services.drive.model.File pickRandomVideo(Drive drive)
            throws IOException {

        String query = String.format(
                "'%s' in parents and mimeType contains 'video/' and trashed = false",
                contentFolderId
        );

        FileList fileList = drive.files()
                .list()
                .setQ(query)
                .setFields("files(id,name)")
                .execute();

        List<com.google.api.services.drive.model.File> files =
                fileList.getFiles();

        if (files == null || files.isEmpty()) {
            logger.info("No files found in content folder.");
            schedulerStatusService.markNoContent(
                    "YOUTUBE_UPLOAD_JOB",
                    LocalDateTime.now()
            );
            return null;
        }

        com.google.api.services.drive.model.File selectedFile =
                files.get(new Random().nextInt(files.size()));

        logger.info("Selected file: {}", selectedFile.getName());
        return selectedFile;
    }

    private File downloadFile(
            Drive drive,
            com.google.api.services.drive.model.File driveFile)
            throws IOException {

        if (driveFile == null || driveFile.getId() == null) {
            throw new IllegalArgumentException("Drive file is null or missing id");
        }

        String safeName = driveFile.getName() != null
                ? driveFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_")
                : "video";

        File localFile = File.createTempFile("yt_upload_", "_" + safeName);

        try (FileOutputStream out = new FileOutputStream(localFile)) {
            drive.files()
                    .get(driveFile.getId())
                    .executeMediaAndDownloadTo(out);
        }

        logger.info("Downloaded drive file {} to local {}",
                driveFile.getName(),
                localFile.getAbsolutePath());

        return localFile;
    }

    // ================= YOUTUBE LOGIC =================

    private boolean uploadToYouTube(
            GoogleCredential credential,
            File localFile,
            UploadJob job) {

        try {
            YouTube youtube =
                    YouTubeClientUtil.buildYouTubeClient(
                            HTTP_TRANSPORT,
                            JSON_FACTORY,
                            credential,
                            applicationName
                    );

            VideoSnippet snippet = buildSnippet();
            VideoStatus status = buildStatus();

            Video videoMetadata = new Video();
            videoMetadata.setSnippet(snippet);
            videoMetadata.setStatus(status);

            InputStreamContent mediaContent =
                    new InputStreamContent(
                            "video/*",
                            new FileInputStream(localFile)
                    );
            mediaContent.setLength(localFile.length());

            YouTube.Videos.Insert request =
                    youtube.videos()
                            .insert("snippet,status",
                                    videoMetadata,
                                    mediaContent);

            MediaHttpUploader uploader =
                    request.getMediaHttpUploader();

            uploader.setDirectUploadEnabled(false);
            uploader.setProgressListener(u ->
                    logger.info("Upload state: {} progress: {}",
                            u.getUploadState(),
                            u.getProgress()));

            Video returnedVideo = request.execute();

            logger.info("Upload completed! Video ID: {}",
                    returnedVideo.getId());

            job.setYoutubeVideoId(returnedVideo.getId());
            return true;

        } catch (Exception e) {
            logger.error("Upload failed! File will NOT be moved.", e);
            return false;
        }
    }

    private VideoSnippet buildSnippet() {

        VideoSnippet snippet = new VideoSnippet();
        snippet.setTitle(title != null ? title : "Auto short");
        snippet.setDescription(description != null ? description : "");

        if (tagsCsv != null && !tagsCsv.isEmpty()) {
            snippet.setTags(List.of(tagsCsv.split(",")));
        }

        snippet.setCategoryId("22");
        return snippet;
    }

    private VideoStatus buildStatus() {
        VideoStatus status = new VideoStatus();
        status.setPrivacyStatus("public");
        return status;
    }

    // ================= POST-UPLOAD =================

    private void moveFileToPostedFolder(
            Drive drive,
            com.google.api.services.drive.model.File selectedFile) {

        try {
            drive.files()
                    .update(selectedFile.getId(), null)
                    .setAddParents(postedFolderId)
                    .setRemoveParents(contentFolderId)
                    .execute();

            logger.info("Moved file to posted folder in Drive.");

        } catch (Exception e) {
            logger.error(
                    "Failed to move file in Drive after successful upload.", e);
        }
    }

    private void cleanupLocalFile(File localFile) {

        if (localFile.exists() && localFile.delete()) {
            logger.info("Deleted local file: {}",
                    localFile.getAbsolutePath());
        } else {
            logger.warn("Failed to delete local file: {}",
                    localFile.getAbsolutePath());
        }
    }
}
