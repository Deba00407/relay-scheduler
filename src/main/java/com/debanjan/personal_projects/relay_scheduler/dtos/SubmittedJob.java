package com.debanjan.personal_projects.relay_scheduler.dtos;


import com.debanjan.personal_projects.relay_scheduler.commons.JobPriority;
import com.debanjan.personal_projects.relay_scheduler.commons.JobType;
import jakarta.annotation.Nullable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Instant;
import java.util.Map;

public record SubmittedJob(
        @NotNull
        JobType type,

        @Nullable
        @NotEmpty
        String jobName,

        @Nullable
        String endpoint,

        @NotEmpty
        Map<String, Object> payload,

        @Enumerated(EnumType.STRING)
        JobPriority priority,

        @Nullable
        String timeZone, // if null, then defaults to "UTC"

        @Positive
        Integer maxAttempts,

        @FutureOrPresent(message = "Scheduled time must be in the present or future")
        Instant runAt
) {}
