package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.commons.JobPriority;
import com.debanjan.personal_projects.relay_scheduler.commons.JobStatus;
import com.debanjan.personal_projects.relay_scheduler.dtos.NextJob;
import com.debanjan.personal_projects.relay_scheduler.dtos.SubmittedJob;
import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import com.debanjan.personal_projects.relay_scheduler.repositories.JobRepository;
import com.debanjan.personal_projects.relay_scheduler.repositories.RunnableJobsRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Run each save execution in a fresh transaction
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public UUID saveJob(SubmittedJob job){
        Instant runAt = job.runAt() != null ? job.runAt() : Instant.now();

        JobsEntity newJobEntity = JobsEntity.builder()
                .jobName(job.jobName() != null ? job.jobName() : "job@" + Instant.now())
                .payload(job.payload())
                .priority(job.priority() != null ? job.priority() : JobPriority.NORMAL)
                .maxAttempts(job.maxAttempts())
                .cronExpression(Objects.toString(job.payload().get("cron_exp"), null))
                .timeZone(Objects.toString(job.payload().get("time_zone"), "UTC"))
                .runAt(runAt)
                .build();

        return jobRepository.save(newJobEntity).getJob_id();
    }

    public NextJob getNextJob() {
        Optional<JobsEntity> nextJob = jobRepository.findFirstByOrderByPriorityDesc();
        return NextJob.builder()
                .jobId(nextJob.map(JobsEntity::getJob_id).orElse(null))
                .build();
    }
}
