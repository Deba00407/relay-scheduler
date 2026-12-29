package com.debanjan.personal_projects.relay_scheduler.controllers;

import com.debanjan.personal_projects.relay_scheduler.dtos.HttpResponse;
import com.debanjan.personal_projects.relay_scheduler.dtos.SubmittedJob;
import com.debanjan.personal_projects.relay_scheduler.services.JobService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
public class Acceptor {

    private final JobService jobService;

    public Acceptor(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/submit")
    ResponseEntity<HttpResponse> acceptJob(@NotNull @RequestBody SubmittedJob submittedJob) {
        String endpointResponse = jobService.fetchEndpoint(submittedJob.endpoint());
        HttpResponse response = HttpResponse.builder()
                .response(endpointResponse)
                .timeStamp(Instant.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/hello")
    ResponseEntity<Map<String, String>> sayHello(){
        return ResponseEntity.ok(Map.of("message", "Hello World!"));
    }
}
