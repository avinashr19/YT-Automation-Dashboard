package com.main.yt.controller.youtube;

import com.main.yt.service.youtube.ManualActionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/actions")
public class AdminManualActionController {

    private final ManualActionService manualActionService;

    public AdminManualActionController(ManualActionService manualActionService) {
        this.manualActionService = manualActionService;
    }

    @PostMapping("/trigger-upload")
    public ResponseEntity<String> triggerUpload() throws Exception {
        manualActionService.triggerUploadNow();
        return ResponseEntity.ok("Upload triggered successfully");
    }

   /* @PostMapping("/retry-failed")
    public ResponseEntity<String> retryFailed() {
        int count = manualActionService.retryFailedJobs();
        return ResponseEntity.ok("Retry started for " + count + " jobs");
    }*/

    @PostMapping("/pause-scheduler")
    public ResponseEntity<String> pauseScheduler() {
        manualActionService.pauseScheduler();
        return ResponseEntity.ok("Scheduler paused");
    }

    @PostMapping("/resume-scheduler")
    public ResponseEntity<String> resumeScheduler() {
        manualActionService.resumeScheduler();
        return ResponseEntity.ok("Scheduler resumed");
    }

    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> cleanup() {
        // int removed = manualActionService.cleanupOldJobs();
        // return ResponseEntity.ok("Removed " + removed + " old jobs");
        return ResponseEntity.ok("CleanUp endpoint is disabled");
    }
}

