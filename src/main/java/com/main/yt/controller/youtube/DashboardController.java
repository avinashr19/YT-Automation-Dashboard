package com.main.yt.controller.youtube;

import com.main.yt.dto.UploadJobDTO;
import com.main.yt.entities.youtube.UploadJob;
import com.main.yt.repository.youtube.UploadJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    UploadJobRepository uploadJobRepository;

    // List last 50 uploads
    @GetMapping("/uploads")
    public List<UploadJobDTO> getUploads() {
        return uploadJobRepository.findAll(
                        PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "startedAt"))
                )
                .stream()
                .map(job -> new UploadJobDTO(
                        job.getId(),
                        job.getFileName(),
                        job.getYoutubeVideoId(),
                        job.getStatus().name(),
                        job.getStartedAt(),
                        job.getEndedAt(),
                        job.getErrorMessage()
                ))
                .toList();
    }

    // Metrics
    @GetMapping("/metrics")
    public Map<String, Long> getMetrics() {
        Map<String, Long> metrics = new HashMap<>();
        metrics.put("totalUploads", uploadJobRepository.count());
        metrics.put("successCount", uploadJobRepository.countByStatus(UploadJob.Status.SUCCESS));
        metrics.put("failedCount", uploadJobRepository.countByStatus(UploadJob.Status.FAILED));
        metrics.put("noContentCount", uploadJobRepository.countByStatus(UploadJob.Status.NO_CONTENT));
        return metrics;
    }
}

