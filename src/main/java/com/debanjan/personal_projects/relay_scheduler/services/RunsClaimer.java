package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.dtos.ClaimedRun;
import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import com.debanjan.personal_projects.relay_scheduler.repositories.RunnableJobsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RunsClaimer {
    private final RunnableJobsRepository runnableJobsRepository;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public List<ClaimedRun> claimJobs(String workerId, int limit) {
        List<RunEntity> locked = runnableJobsRepository.lockPendingJobs(limit);
        Instant now = Instant.now();

        // claim all locked jobs
        locked.forEach(run -> run.claim(workerId, now));

        return locked.stream().map(r -> ClaimedRun.builder()
                        .id(r.getId())
                        .payload(r.getJob().getPayload())
                        .attempt(r.getAttemptCount())
                        .maxAttempts(r.getJob().getMaxAttempts())
                        .build())
                .toList();
    }
}
