package com.main.yt.service.youtube;

import com.main.yt.entities.youtube.SchedulerStatus;
import com.main.yt.repository.youtube.SchedulerStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SchedulerStatusService {

    @Autowired
    private SchedulerStatusRepository repo;

    public void markRunning(String name) {
        SchedulerStatus s = repo.findBySchedulerName(name);
        s.setStatus("RUNNING");
        s.setLastRunStart(LocalDateTime.now());
        s.setUpdatedAt(LocalDateTime.now());
        repo.save(s);
    }

    public void markSuccess(String name, LocalDateTime end) {
        SchedulerStatus s = repo.findBySchedulerName(name);
        s.setStatus("IDLE");
        s.setLastRunEnd(end);
        s.setLastRunStatus("SUCCESS");
        s.setLastError(null);
        s.setUpdatedAt(LocalDateTime.now());
        repo.save(s);
    }

    public void markFailed(String name, String error) {
        SchedulerStatus s = repo.findBySchedulerName(name);
        s.setStatus("FAILED");
        s.setLastRunStatus("FAILED");
        s.setLastError(error);
        s.setUpdatedAt(LocalDateTime.now());
        repo.save(s);
    }

    public void markNoContent(String name, LocalDateTime end) {
        SchedulerStatus s = repo.findBySchedulerName(name);
        s.setStatus("IDLE");
        s.setLastRunEnd(end);
        s.setLastRunStatus("SUCCESS");
        s.setLastError(null);
        s.setUpdatedAt(LocalDateTime.now());
        repo.save(s);
    }
}

