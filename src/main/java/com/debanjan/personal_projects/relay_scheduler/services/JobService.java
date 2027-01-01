package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.commons.JobPriority;
import com.debanjan.personal_projects.relay_scheduler.dtos.SubmittedJob;
import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import com.debanjan.personal_projects.relay_scheduler.exceptions.InvalidJobException;
import com.debanjan.personal_projects.relay_scheduler.repositories.JobRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    private void validateJob(String cron, String timeZone) throws InvalidJobException {
        // Validate Timezone
        if (timeZone == null || timeZone.isBlank()) {
            throw new InvalidJobException("Timezone must not be blank", null);
        }

        ZoneId zoneId;
        try {
            zoneId = ZoneId.of(timeZone);
        } catch (DateTimeException e) {
            throw new InvalidJobException("Invalid timezone: " + timeZone, e);
        }

        // Validate Cron Expression (Spring expects 6 fields: sec min hour day month weekday)
        if (cron == null || cron.isBlank()) {
            throw new InvalidJobException("Cron expression must not be blank", null);
        }

        CronExpression expression;
        try {
            expression = CronExpression.parse(cron);
        } catch (IllegalArgumentException e) {
            throw new InvalidJobException("Invalid cron expression:" + cron, e);
        }

        // ensure the cron actually has a future firing time
        // (Prevents null run_at constraint errors later when scheduling)
        if (expression.next(ZonedDateTime.now(zoneId)) == null) {
            throw new InvalidJobException("Cron expression will never trigger in the future: " + cron, null);
        }
    }

    // Run each save execution in a fresh transaction
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public UUID saveJob(SubmittedJob job){
        Instant runAt = job.runAt() != null ? job.runAt() : Instant.now();

        String cronExpression = Objects.toString(job.payload().get("cron_exp"), null);
        String timeZone = Objects.toString(job.payload().get("time_zone"), "UTC");

        // validate cron and timeZone before accepting job
        validateJob(cronExpression, timeZone);

        JobsEntity newJobEntity = JobsEntity.builder()
                .jobName(job.jobName() != null ? job.jobName() : "job@" + Instant.now())
                .payload(job.payload())
                .priority(job.priority() != null ? job.priority() : JobPriority.NORMAL)
                .maxAttempts(job.maxAttempts())
                .cronExpression(cronExpression)
                .timeZone(timeZone)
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
