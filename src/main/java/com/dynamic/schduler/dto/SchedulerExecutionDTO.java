package com.dynamic.schduler.dto;

import java.time.LocalDateTime;

import com.dynamic.schduler.enums.ExecutionStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SchedulerExecutionDTO {
    
    private Long id;
    
    private Long schedulerId;
    
    private LocalDateTime executionStartTime;
    
    private LocalDateTime executionEndTime;
    
    private ExecutionStatus status;
    
    private String result;
    
    private String errorMessage;
    
    private Long durationMs;
    
    private LocalDateTime createdAt;
}
