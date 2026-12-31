package com.debanjan.personal_projects.relay_scheduler.repositories;

import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<JobsEntity, UUID> {
    @Query(
            value = """
                            SELECT * FROM jobs
                                    WHERE job_status = 'SUBMITTED' AND run_at <= :now
                                    ORDER BY run_at LIMIT 100
                                    FOR UPDATE SKIP LOCKED
                    
                    """, nativeQuery = true
    )
    List<JobsEntity> lockDueJobs(@Param("now") Instant now);
}
