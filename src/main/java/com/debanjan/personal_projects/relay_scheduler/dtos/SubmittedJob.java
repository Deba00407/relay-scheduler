package com.debanjan.personal_projects.relay_scheduler.dtos;


import com.debanjan.personal_projects.relay_scheduler.commons.JobType;

import java.util.Map;

public record SubmittedJob(
        JobType type,
        String endpoint,
        Map<String, String> arguments
) {}
