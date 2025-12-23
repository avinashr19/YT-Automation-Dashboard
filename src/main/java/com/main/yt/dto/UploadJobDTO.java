package com.main.yt.dto;

import java.time.LocalDateTime;

public record UploadJobDTO(
        Long id,
        String fileName,
        String youtubeVideoId,
        String status,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        String errorMessage
) {}

