package com.debanjan.personal_projects.relay_scheduler.dtos;

import lombok.Builder;

import java.util.Map;
import java.util.UUID;

@Builder
public record ClaimedRun(
        UUID id,
        Map<String, Object> payload,
        int attempt,
        int maxAttempts
) {}
