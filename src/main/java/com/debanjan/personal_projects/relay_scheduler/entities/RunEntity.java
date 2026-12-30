package com.debanjan.personal_projects.relay_scheduler.entities;

import com.debanjan.personal_projects.relay_scheduler.commons.JobStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "runnable_jobs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_run_job_scheduled_for",
                        columnNames = {"job_id", "scheduled_for"}
                )
        }
)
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
    private JobStatus status;          // PENDING, RUNNING, SUCCEEDED, FAILED

    @NotNull
    private Instant scheduledFor;

    @NotNull
    private Instant availableAt;       // pushed later for retry backoff

    @Builder.Default
    private Integer attemptCount = 0;

    @NotNull
    private String workerId;

    private String errorMessage;

    @Column(updatable = false)
    private Instant startedAt;

    private Instant finishedAt;
}
