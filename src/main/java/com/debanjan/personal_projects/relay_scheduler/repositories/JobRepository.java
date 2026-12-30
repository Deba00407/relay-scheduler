package com.debanjan.personal_projects.relay_scheduler.repositories;

import com.debanjan.personal_projects.relay_scheduler.entities.JobsEntity;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<JobsEntity, UUID> {

    Optional<JobsEntity> findFirstByOrderByPriorityDesc();
}
