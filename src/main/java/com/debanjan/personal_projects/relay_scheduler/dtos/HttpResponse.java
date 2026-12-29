package com.debanjan.personal_projects.relay_scheduler.dtos;

import lombok.Builder;

import java.time.Instant;

@Builder
public record HttpResponse(
        Instant timeStamp,
        String response
) {}
