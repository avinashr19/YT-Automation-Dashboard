package com.main.yt.scheduler;

import com.main.yt.config.UploadScheduleProperties;
import com.main.yt.service.youtube.DriveYoutubeUploadService;
import com.main.yt.service.youtube.SchedulerService;
import com.main.yt.service.youtube.SchedulerStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.*;
import java.util.Date;
import java.util.Random;

@Component
public class DailyUploadPlanner {

    private static final Logger logger = LoggerFactory.getLogger(DailyUploadPlanner.class);


    private final TaskScheduler scheduler;
    private final DriveYoutubeUploadService uploadService;
    private final UploadScheduleProperties props;
    private final SchedulerService schedulerService;
    private final SchedulerStatusService schedulerStatusService;

    private final ZoneId zoneId;

    public DailyUploadPlanner(
            TaskScheduler scheduler,
            DriveYoutubeUploadService uploadService,
            UploadScheduleProperties props, SchedulerService schedulerService, SchedulerStatusService schedulerStatusService) {

        this.scheduler = scheduler;
        this.uploadService = uploadService;
        this.props = props;
        this.zoneId = ZoneId.of(props.getTimezone());
        this.schedulerService = schedulerService;
        this.schedulerStatusService = schedulerStatusService;
    }

    @PostConstruct
    public void scheduleToday() {
        scheduleForDate(LocalDate.now(zoneId));
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Kolkata")
    public void scheduleTomorrow() {
        scheduleForDate(LocalDate.now(zoneId).plusDays(1));
    }

    private void scheduleForDate(LocalDate date) {

        for (String time : props.getTimes()) {

            LocalTime baseTime = LocalTime.parse(time);

            int jitterMinutes =
                    props.getJitter().getMinMinutes()
                            + new Random().nextInt(
                            props.getJitter().getMaxMinutes()
                                    - props.getJitter().getMinMinutes() + 1
                    );

            LocalDateTime executionTime =
                    LocalDateTime.of(date, baseTime)
                            .plusMinutes(jitterMinutes);

            ZonedDateTime zonedExecution =
                    executionTime.atZone(zoneId);

            if (zonedExecution.isBefore(ZonedDateTime.now(zoneId))) {
                continue; // skip past times
            }

            scheduler.schedule(
                    () -> runUploadSafe(zonedExecution),
                    Date.from(zonedExecution.toInstant())
            );
        }
    }

    private void runUploadSafe(ZonedDateTime scheduledTime) {
        try {
            if (schedulerService.isPaused()) {
                return;
            }
            schedulerStatusService.markRunning("YOUTUBE_UPLOAD_JOB");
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
        }
    }

    @PostConstruct
    public void verifyConfig() {
        logger.info("Upload timezone  : {}", props.getTimezone());
        logger.info("Upload times     : {}", props.getTimes());
        logger.info("Upload jitter    : {}–{} minutes",
                props.getJitter().getMinMinutes(),
                props.getJitter().getMaxMinutes());
    }
}

