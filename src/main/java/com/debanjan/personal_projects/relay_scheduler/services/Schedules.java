package com.debanjan.personal_projects.relay_scheduler.services;


import jakarta.annotation.Nullable;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class Schedules {
    private Schedules() {};

    public static Instant next(@Nullable String cron, String zone, Instant after){
        if(cron == null) {
            return null;
        }

        ZonedDateTime nextRunAt = CronExpression.parse(cron).
                next(ZonedDateTime.now(ZoneId.of(zone)));

        return nextRunAt == null ? null : nextRunAt.toInstant();
    }
}
