package com.dynamic.schduler.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dynamic.schduler.model.SchedulerExecution;

@Repository
public interface SchedulerExecutionRepository extends JpaRepository<SchedulerExecution, Long> {
    Page<SchedulerExecution> findBySchedulerId(Long schedulerId, Pageable pageable);
    List<SchedulerExecution> findBySchedulerIdOrderByCreatedAtDesc(Long schedulerId);
}