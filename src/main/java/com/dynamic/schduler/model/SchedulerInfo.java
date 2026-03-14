package com.dynamic.schduler.model;

import java.time.LocalDateTime;

import com.dynamic.schduler.enums.FrequencyType;
import com.dynamic.schduler.enums.SchedulerStatus;
import com.dynamic.schduler.enums.TaskType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "schedulers")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SchedulerInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Quartz references
    @Column(nullable = false, unique = true)
    private String quartzJobName;
    
    @Column(nullable = false)
    private String quartzJobGroup;
    
    @Column(nullable = false, unique = true)
    private String quartzTriggerName;
    
    @Column(nullable = false)
    private String quartzTriggerGroup;
    
    // Business properties
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskType taskType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchedulerStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FrequencyType frequencyType;
    
    private Integer frequencyValue;
    
    @Column(length = 500)
    private String cronExpression;
    
    @Column(nullable = false)
    private LocalDateTime startDateTime;
    
    private LocalDateTime endDateTime;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String updatedBy;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
