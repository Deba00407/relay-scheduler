package com.debanjan.personal_projects.relay_scheduler.dtos;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record HttpResponse(
        Instant timeStamp,
        String response,
        Map<String, Object> arguments
) {}
