package com.main.yt.service.youtube;

import com.main.yt.repository.youtube.UploadJobRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ManualActionService {

    private final DriveYoutubeUploadService uploadJobService;
    private final SchedulerService schedulerService;
    private final UploadJobRepository uploadJobRepository;

    public ManualActionService(DriveYoutubeUploadService uploadJobService, SchedulerService schedulerService, UploadJobRepository uploadJobRepository) {
        this.uploadJobService = uploadJobService;
        this.schedulerService = schedulerService;
        this.uploadJobRepository = uploadJobRepository;
    }

    public void triggerUploadNow() throws Exception {
        uploadJobService.runUploader();
    }

    public void pauseScheduler() {
        schedulerService.pause();
    }

    public void resumeScheduler() {
        schedulerService.resume();
    }

    public int cleanupOldJobs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        return uploadJobRepository.deleteOlderThan(cutoff);
    }
}

