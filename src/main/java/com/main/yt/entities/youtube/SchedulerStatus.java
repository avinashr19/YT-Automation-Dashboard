package com.main.yt.entities.youtube;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scheduler_status")
public class SchedulerStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scheduler_name", unique = true, nullable = false)
    private String schedulerName;

    @Column(name = "status")
    private String status; // RUNNING, IDLE, FAILED

    @Column(name = "last_run_start")
    private LocalDateTime lastRunStart;

    @Column(name = "last_run_end")
    private LocalDateTime lastRunEnd;

    @Column(name = "last_run_status")
    private String lastRunStatus; // SUCCESS, FAILED, NO_CONTENT

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "next_run_time")
    private LocalDateTime nextRunTime;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /* Getters & Setters */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSchedulerName() {
        return schedulerName;
    }

    public void setSchedulerName(String schedulerName) {
        this.schedulerName = schedulerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getLastRunStart() {
        return lastRunStart;
    }

    public void setLastRunStart(LocalDateTime lastRunStart) {
        this.lastRunStart = lastRunStart;
    }

    public LocalDateTime getLastRunEnd() {
        return lastRunEnd;
    }

    public void setLastRunEnd(LocalDateTime lastRunEnd) {
        this.lastRunEnd = lastRunEnd;
    }

    public String getLastRunStatus() {
        return lastRunStatus;
    }

    public void setLastRunStatus(String lastRunStatus) {
        this.lastRunStatus = lastRunStatus;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public LocalDateTime getNextRunTime() {
        return nextRunTime;
    }

    public void setNextRunTime(LocalDateTime nextRunTime) {
        this.nextRunTime = nextRunTime;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

