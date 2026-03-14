package com.dynamic.schduler.model;

import java.time.LocalDateTime;

import com.dynamic.schduler.enums.ExecutionStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "scheduler_executions")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SchedulerExecution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long schedulerId;
    
    private LocalDateTime executionStartTime;
    private LocalDateTime executionEndTime;
    
    @Enumerated(EnumType.STRING)
    private ExecutionStatus status;
    
    @Column(columnDefinition = "TEXT")
    private String result;
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage;
    
    private Long durationMs;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
   
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}