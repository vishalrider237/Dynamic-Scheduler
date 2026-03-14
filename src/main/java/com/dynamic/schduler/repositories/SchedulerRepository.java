package com.dynamic.schduler.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.quartz.Scheduler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.dynamic.schduler.enums.SchedulerStatus;
import com.dynamic.schduler.model.SchedulerInfo;

@Repository
public interface SchedulerRepository extends JpaRepository<SchedulerInfo, Long> {
    
    Optional<SchedulerInfo> findByName(String name);
    
    List<SchedulerInfo> findByStatus(SchedulerStatus status);
    
    @Query("SELECT s FROM SchedulerInfo s WHERE s.status = :status AND s.startDateTime <= :now AND (s.endDateTime IS NULL OR s.endDateTime > :now)")
    List<SchedulerInfo> findActiveSchedulersToRun(SchedulerStatus status, LocalDateTime now);
    
    List<SchedulerInfo> findByTaskType(String taskType);
}
