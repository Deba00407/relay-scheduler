package com.debanjan.personal_projects.relay_scheduler.dtos;

import jakarta.annotation.Nullable;
import lombok.Builder;

import java.util.UUID;

@Builder
public record NextJob(
        @Nullable UUID jobId
) {
}
