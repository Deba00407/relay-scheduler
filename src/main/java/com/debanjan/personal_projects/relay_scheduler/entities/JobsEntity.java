package com.debanjan.personal_projects.relay_scheduler.entities;

import com.debanjan.personal_projects.relay_scheduler.commons.JobPriority;
import com.debanjan.personal_projects.relay_scheduler.commons.JobStatus;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

@Entity
@Table(name = "jobs")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class JobsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID job_id;

    @NotNull
    private String jobName;

    @Enumerated(EnumType.STRING)
    private JobStatus jobStatus;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.ORDINAL) // Maintain priority for fast querying
    private JobPriority priority;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Column(nullable = false)
    private Instant runAt;

    @NotNull
    private String timeZone;

    @Nullable
    private String cronExpression;

    @Column(updatable = false)
    private Integer maxAttempts;

    @PrePersist
    public void prePersist() {
        if(this.timeZone == null) {
            this.timeZone = TimeZone.getDefault().getID();
        }

        if (this.maxAttempts == null) {
             this.maxAttempts = 3; // default max attempts count
        }

        if (this.jobStatus == null) {
             this.jobStatus = JobStatus.SUBMITTED;
        }
    }
}
