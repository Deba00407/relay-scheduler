package com.debanjan.personal_projects.relay_scheduler.controllers;

import com.debanjan.personal_projects.relay_scheduler.dtos.HttpResponse;
import com.debanjan.personal_projects.relay_scheduler.dtos.NextJob;
import com.debanjan.personal_projects.relay_scheduler.dtos.SubmittedJob;
import com.debanjan.personal_projects.relay_scheduler.services.JobService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
public class JobsController {

    private final JobService jobService;

    public JobsController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/submit")
    ResponseEntity<HttpResponse> submitJob(@NotNull @RequestBody SubmittedJob submittedJob) {
        UUID jobId = jobService.saveJob(submittedJob);
        return ResponseEntity.ok(
                HttpResponse.builder()
                        .timeStamp(Instant.now())
                        .response("Job submitted successfully")
                        .arguments(
                                Map.of("jobId", jobId.toString())
                        )
                        .build()
        );
    }

    @GetMapping("/next")
    ResponseEntity<HttpResponse> nextJob(){
        NextJob nextJob = jobService.getNextJob();
        return ResponseEntity.ok(
                HttpResponse.builder()
                        .timeStamp(Instant.now())
                        .arguments(
                                Map.of("next_job", nextJob)
                        )
                        .build()
        );
    }
}
