package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.dtos.ClaimedRun;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkerService {
    private static final int MAX_WORKERS_IN_FLIGHT = 30;

    private final RunsClaimer claimer;
    private final RunsRecorder recorder;

    private final String workerId = UUID.randomUUID().toString();
    private final ExecutorService threads = Executors.newScheduledThreadPool(MAX_WORKERS_IN_FLIGHT);
    private final Set<UUID> inFlight = ConcurrentHashMap.newKeySet();

    @Scheduled(
            fixedRate = 1500 // poll for new runnable jobs every 1.5s
    )
    public void poll() {
        int available = MAX_WORKERS_IN_FLIGHT - inFlight.size();
        if (available <= 0) return; // no executor threads available to take up jobs

        for (ClaimedRun run : claimer.claimJobs(workerId, available)) {
            inFlight.add(run.id());
            threads.submit(() -> {
                // TODO: execution flow
                try {
                    log.info("Executing claimed job for {}", run.id());
                    Thread.sleep(200); // mimic an execution delay
                    recorder.markSucceeded(run.id(), workerId, run.attempt());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    @Scheduled(
            fixedRate = 10_000 // send a heartbeat every 10s
    )
    public void heartBeat() {
        log.info("Worker: {} sending heartbeat at: {}", workerId, Instant.now());
    }
}
