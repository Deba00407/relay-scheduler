package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.repositories.RunnableJobsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RunsRecorder {

    private final RunnableJobsRepository runnableJobsRepository;

    @Transactional
    public void markSucceeded(
            UUID runId, String workerId, int attempt
    ) {
        Instant now = Instant.now();
        int updatedSuccess = runnableJobsRepository.markSucceeded(runId, workerId, attempt, now);

        if (updatedSuccess == 0) {
            log.warn("Ignored stale result: runId={}, attempt={}", runId, attempt);
        } else {
            log.info("Marked stale result: {} for job: {}", updatedSuccess, runId);
        }
    }

    @Transactional
    public void markFailed(
            UUID runId, String workerId, int attempt, int maxAttempts, String error
    ) {
        Instant now = Instant.now();
        boolean retry = attempt < maxAttempts;

        int updated;
        if (retry) {
            // increase the next run delay in exponential powers of 2
            // with each successive attempt
            // max delay of 5min (i.e. 300s)
            long delaySeconds = Math.min(300, 5L << Math.min(attempt - 1, 6)); // 5, 10, 20...

            updated = runnableJobsRepository.requeue(runId, workerId, attempt, now.plusSeconds(delaySeconds), error);
        } else {
            updated = runnableJobsRepository.markFailed(runId, workerId, attempt, now);
        }

        if (updated == 0) {
            log.warn("Ignored stale failure: runId={}, attempt={}", runId, attempt);
        } else {
            log.info("Run failed: runId={}, attempt={}/{}, willRetry={}",
                    runId, attempt, maxAttempts, retry);
        }
    }
}
