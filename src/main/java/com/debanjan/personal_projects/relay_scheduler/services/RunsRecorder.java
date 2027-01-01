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
        }else{
            log.info("Marked stale result: {} for job: {}", updatedSuccess, runId);
        }
    }

    @Transactional
    public void markFailed(
            UUID runId, String workerId, int attempt
    ) {
        //TODO: Implement
    }
}
