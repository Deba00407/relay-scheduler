package com.debanjan.personal_projects.relay_scheduler.entities;

import com.debanjan.personal_projects.relay_scheduler.commons.JobStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "runnable_jobs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_run_job_scheduled_for",
                        columnNames = {"job_id", "scheduled_for"}
                ),

                // Bind each worker to one job id so the same worker cannot take up more than 1 job at a time
                @UniqueConstraint(
                        name = "uq_worker_job",
                        columnNames = {"worker_id", "job_id"}
                )
        }
)
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RunEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private JobsEntity job; // recurring jobs may have multiple entries, hence many to one

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private JobStatus status = JobStatus.PENDING;          // PENDING, RUNNING, SUCCEEDED, FAILED, PENDING by default

    @NotNull
    private Instant scheduledFor;

    @NotNull
    private Instant availableAt;       // pushed later for retry backoff

    @Builder.Default
    private Integer attemptCount = 0;

    private String workerId; // kept nullable, as in the beginning it is null

    private String errorMessage;

    private Instant leaseUntil; // time period for which this task can be borrowed

    private Instant startedAt;

    private Instant finishedAt;

    private static final int DEFAULT_LEASE_SECONDS = 30; // lease for 30 seconds by default

    public void claim(String workerId, Instant now){
        claim(workerId, now, DEFAULT_LEASE_SECONDS);
    }

    public void claim(String workerId, Instant now, int leaseForSeconds){
        status = JobStatus.RUNNING;
        this.workerId = workerId;
        startedAt = now;
        leaseUntil = now.plusSeconds(leaseForSeconds);
        attemptCount++;
    }

    public void renewLease(Instant now){
        leaseUntil = now.plusSeconds(DEFAULT_LEASE_SECONDS);
    }
}
