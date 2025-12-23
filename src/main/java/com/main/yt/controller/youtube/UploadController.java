package com.main.yt.controller.youtube;

;
import com.main.yt.service.youtube.DriveYoutubeUploadService;
import net.bytebuddy.asm.Advice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
public class UploadController {

    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);

    @Autowired
    DriveYoutubeUploadService driveYoutubeUploadService;

    @GetMapping("/run")
    public ResponseEntity<String> runUploader() {
        logger.info("Received request to trigger uploader");

        CompletableFuture.runAsync(() -> {
            try {
                driveYoutubeUploadService.runUploader();
            } catch (Exception e) {
                logger.error("Error while running uploader", e);
            }
        });

        return ResponseEntity.accepted().body("Upload task triggered");
    }
}
