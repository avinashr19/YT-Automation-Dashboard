package com.main.yt.controller.youtube;

import com.main.yt.dto.DriveVideoDto;
import com.main.yt.entities.youtube.SchedulerStatus;
import com.main.yt.entities.youtube.UploadJob;
import com.main.yt.repository.youtube.SchedulerStatusRepository;
import com.main.yt.repository.youtube.UploadJobRepository;
import com.main.yt.service.drive.DriveContentService;
import com.main.yt.service.youtube.SystemHealthService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
public class DashboardPageController {

    private final UploadJobRepository repository;

    private final SchedulerStatusRepository schedulerStatusRepository;

    private final SystemHealthService systemHealthService;

    private final DriveContentService driveContentService;

    public DashboardPageController(UploadJobRepository repository, SchedulerStatusRepository schedulerStatusRepository, SystemHealthService systemHealthService, DriveContentService driveContentService) {
        this.repository = repository;
        this.schedulerStatusRepository = schedulerStatusRepository;
        this.systemHealthService = systemHealthService;
        this.driveContentService = driveContentService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "5") int size,
                            Model model) {

        Page<UploadJob> uploadsPage = repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startedAt")));
        model.addAttribute("uploadsPage", uploadsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        // Metrics
        Map<String, Long> metrics = new HashMap<>();
        metrics.put("totalUploads", repository.count());
        metrics.put("successCount", repository.countByStatus(UploadJob.Status.SUCCESS));
        metrics.put("failedCount", repository.countByStatus(UploadJob.Status.FAILED));
        metrics.put("noContentCount", repository.countByStatus(UploadJob.Status.NO_CONTENT));
        model.addAttribute("metrics", metrics);

        // Daily chart data
        // --- Real daily chart data from DB (last 7 days) ---
        LocalDate fromDate = LocalDate.now().minusDays(6); // inclusive, last 7 days
        List<Object[]> rows = repository.findDailyCountsSince(fromDate);

        // map SQL date -> count
        Map<LocalDate, Long> countsByDate = rows.stream()
                .collect(Collectors.toMap(
                        r -> ((java.sql.Date) r[0]).toLocalDate(),
                        r -> ((Number) r[1]).longValue()
                ));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM", Locale.ENGLISH);

        // Create chronological lists (oldest -> newest)
        List<LocalDate> last7 = IntStream.rangeClosed(0, 6)
                .mapToObj(i -> fromDate.plusDays(i))
                .collect(Collectors.toList());

        List<String> dailyLabels = last7.stream()
                .map(d -> d.format(fmt))
                .collect(Collectors.toList());

        List<Integer> dailyCounts = last7.stream()
                .map(d -> countsByDate.getOrDefault(d, 0L).intValue())
                .collect(Collectors.toList());

        model.addAttribute("dailyLabels", dailyLabels);
        model.addAttribute("dailyCounts", dailyCounts);


        SchedulerStatus scheduler =
                schedulerStatusRepository.findBySchedulerName("YOUTUBE_UPLOAD_JOB");
        model.addAttribute("scheduler", scheduler);


        // Next video from Drive (FIFO)
        Optional<DriveVideoDto> nextVideo =
                driveContentService.getNextVideoFifo();

        model.addAttribute("nextVideo", nextVideo.orElse(null));

        // Next five videos from Drive (FIFO)
        List<DriveVideoDto> nextFiveVideos =
                driveContentService.getNextFiveVideosFifo();

        model.addAttribute("nextFiveVideos", nextFiveVideos);

        return "dashboard";
    }

    @GetMapping("/admin/health")
    public String systemHealth(Model model) {
        model.addAttribute("health", systemHealthService.getHealth());
        return "admin/system-health";
    }

    @GetMapping("/admin/manual-actions")
    public String manualActions() {
        return "admin/manual-actions";
    }
}

