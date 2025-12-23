package com.main.yt.controller.youtube;

import com.main.yt.service.drive.DriveContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/api/drive")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDriveController {

    private final DriveContentService driveContentService;

    public AdminDriveController(DriveContentService driveContentService) {
        this.driveContentService = driveContentService;
    }

    @GetMapping("/next-video")
    public ResponseEntity<?> getNextVideo() {

        return driveContentService.getNextVideoFifo()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.ok(Map.of(
                                "message", "No videos available for upload"
                        ))
                );
    }
}

