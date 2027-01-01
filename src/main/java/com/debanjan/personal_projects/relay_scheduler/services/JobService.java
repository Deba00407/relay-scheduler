package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.commons.JobPriority;
import com.debanjan.personal_projects.relay_scheduler.dtos.SubmittedJob;
import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import com.debanjan.personal_projects.relay_scheduler.repositories.JobRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Run each save execution in a fresh transaction
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public UUID saveJob(SubmittedJob job){
        Instant runAt = job.runAt() != null ? job.runAt() : Instant.now();

        // TODO: Validate job timezone and cron expression before db save

        JobsEntity newJobEntity = JobsEntity.builder()
                .jobName(job.jobName() != null ? job.jobName() : "job@" + Instant.now())
                .payload(job.payload())
                .priority(job.priority() != null ? job.priority() : JobPriority.NORMAL)
                .maxAttempts(job.maxAttempts())
                .cronExpression(Objects.toString(job.payload().get("cron_exp"), null))
                .timeZone(Objects.toString(job.payload().get("time_zone"), "UTC"))
                .runAt(runAt)
                .build();

        JobsEntity saved = jobRepository.save(newJobEntity);

        String msg = String.format("Job accepted: jobId=%s, name=%s, priority=%s, runAt=%s",
                saved.getJobId(), saved.getJobName(), saved.getPriority(), saved.getRunAt());

        // Log success only after new job has been saved to db
        log.info(msg);

        return saved.getJobId();
    }
}
