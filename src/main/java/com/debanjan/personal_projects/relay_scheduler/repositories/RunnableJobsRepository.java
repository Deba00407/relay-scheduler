package com.debanjan.personal_projects.relay_scheduler.repositories;

import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface RunnableJobsRepository extends JpaRepository<RunEntity, UUID> {

    @Query(
            value = """
            SELECT * FROM runnable_jobs
            WHERE status = 'PENDING' AND available_at <= now()
            ORDER BY available_at
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true
    )
    List<RunEntity> lockPendingJobs(@Param("limit") int limit);


    @Modifying
    @Query(value = """
        update RunEntity r
        set r.status = 'SUCCEEDED', r.finishedAt = :now, r.leaseUntil = null
        where r.id = :id and r.workerId = :workerId
          and r.attemptCount = :attempt and r.status = 'RUNNING'
        """)
    int markSucceeded(@Param("id") UUID id, @Param("workerId") String workerId,
                      @Param("attempt") int attempt, @Param("now") Instant now);

    @Modifying
    @Query("""
        update RunEntity r
        set r.status = 'PENDING', r.availableAt = :availableAt, r.errorMessage = :error,
            r.workerId = null, r.leaseUntil = null
        where r.id = :id and r.workerId = :workerId
          and r.attemptCount = :attempt and r.status = 'RUNNING'
        """)
    int requeue(@Param("id") UUID id, @Param("workerId") String workerId,
                @Param("attempt") int attempt, @Param("availableAt") Instant availableAt,
                @Param("error") String error);

    @Modifying
    @Query(value = """
        update RunEntity r
        set r.status = 'FAILED', r.finishedAt = :now, r.leaseUntil = null
        where r.id = :id and r.workerId = :workerId
          and r.attemptCount = :attempt and r.status = 'RUNNING'
        """)
    int markFailed(@Param("id") UUID id, @Param("workerId") String workerId,
                      @Param("attempt") int attempt, @Param("now") Instant now);
}
