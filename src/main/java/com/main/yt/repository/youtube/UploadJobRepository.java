package com.main.yt.repository.youtube;

import com.main.yt.entities.youtube.UploadJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface UploadJobRepository
        extends JpaRepository<UploadJob, Long> {

    long countByStatus(UploadJob.Status status);

    Page<UploadJob> findAll(Pageable pageable);

    // returns rows: [date, count] for started_at >= :from - last 7 days data from current date
    @Query(value = "SELECT CAST(started_at AS date) AS day, COUNT(*) AS cnt " +
            "FROM upload_job " +
            "WHERE started_at >= :from " +
            "GROUP BY day " +
            "ORDER BY day DESC",
            nativeQuery = true)
    List<Object[]> findDailyCountsSince(LocalDate from);

    List<UploadJob> findByStatus(UploadJob.Status status);

    @Modifying
    @Transactional
    @Query("DELETE FROM UploadJob j WHERE j.endedAt < :cutoff")
    int deleteOlderThan(@Param("cutoff") LocalDateTime cutoff);
}

