package com.main.yt.repository.youtube;

import com.main.yt.entities.youtube.SchedulerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchedulerStatusRepository
        extends JpaRepository<SchedulerStatus, Long> {

    SchedulerStatus findBySchedulerName(String schedulerName);
}
