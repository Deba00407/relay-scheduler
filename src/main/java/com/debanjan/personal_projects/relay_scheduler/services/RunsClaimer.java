package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import com.debanjan.personal_projects.relay_scheduler.repositories.RunnableJobsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RunsClaimer {
    private final RunnableJobsRepository runnableJobsRepository;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public List<UUID> claimJobs(String workedId, int limit){
        List<RunEntity> locked = runnableJobsRepository.lockPendingJobs(limit);
        Instant now = Instant.now();

        // claim all locked jobs
        locked.forEach(run -> run.claim(workedId, now));

        return locked.stream().map(RunEntity::getId).toList();
    }
}
