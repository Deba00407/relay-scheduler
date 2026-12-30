package com.debanjan.personal_projects.relay_scheduler.repositories;

import com.debanjan.personal_projects.relay_scheduler.entities.RunEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RunnableJobsRepository extends JpaRepository<RunEntity, UUID> {
}
