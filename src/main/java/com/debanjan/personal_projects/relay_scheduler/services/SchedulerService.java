package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.commons.JobStatus;
import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import com.debanjan.personal_projects.relay_scheduler.repositories.JobRepository;
import com.debanjan.personal_projects.relay_scheduler.repositories.RunnableJobsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {

    private final JobRepository jobRepository;
    private final RunnableJobsRepository runnableJobsRepository;

    // Every 2 seconds, the scheduler loads jobs into runnable db from jobs db
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    @Scheduled(
            fixedRate = 2,
            timeUnit = TimeUnit.SECONDS
    )
    public void scheduleJobs(){
        Instant now = Instant.now();
        log.info("Scheduling jobs for run at {}", now);

        var dueJobs = jobRepository.lockDueJobs(now);

        // load all jobs which can be started now, into the runnable jobs table
        for(JobsEntity job : dueJobs){

            runnableJobsRepository.save(RunEntity.builder()
                    .job(job)
                    .status(JobStatus.PENDING) // update the status as PENDING so workers can claim the job
                    .scheduledFor(job.getRunAt())
                    .availableAt(now)
                    .build());

            // calculate the next run timestamp according to the cron provided
            Instant nextRunAt = Schedules.next(job.getCronExpression(), job.getTimeZone(), now);
            job.setRunAt(nextRunAt);

            jobRepository.save(job);

            log.info("Queued job id={} name={}", job.getJobId(), job.getJobName());
        }
    }
}
