package com.main.yt.scheduler;

import com.main.yt.service.youtube.DriveYoutubeUploadService;
import com.main.yt.service.youtube.SchedulerService;
import com.main.yt.service.youtube.SchedulerStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class YoutubeUploadScheduler {

    private static final Logger logger = LoggerFactory.getLogger(YoutubeUploadScheduler.class);

    private final DriveYoutubeUploadService uploadService;
    private final SchedulerStatusService schedulerStatusService;
    private final SchedulerService schedulerService;

    // prevents parallel execution
    private final AtomicBoolean running = new AtomicBoolean(false);

    public YoutubeUploadScheduler(
            DriveYoutubeUploadService uploadService, SchedulerStatusService schedulerStatusService, SchedulerService schedulerService) {
        this.uploadService = uploadService;
        this.schedulerStatusService = schedulerStatusService;
        this.schedulerService = schedulerService;
    }

    //@Scheduled(cron = "${upload.cron:0 */10 * * * *}") // every 10 mins
    public void triggerUploadJob() {

        if (!running.compareAndSet(false, true)) {
            logger.warn("Upload job already running. Skipping this run.");
            return;
        }

        if (schedulerService.isPaused()) {
            return;
        }

        logger.info("Scheduler triggered upload job");

        schedulerStatusService.markRunning("YOUTUBE_UPLOAD_JOB");

        try {
            uploadService.runUploader();

            // Job completed successfully
            schedulerStatusService.markSuccess(
                    "YOUTUBE_UPLOAD_JOB",
                    LocalDateTime.now()
            );

        } catch (Exception e) {
            logger.error("Scheduler failed", e);
            schedulerStatusService.markFailed(
                    "YOUTUBE_UPLOAD_JOB",
                    e.getMessage()
            );

        } finally {
            running.set(false);
        }
    }
}
