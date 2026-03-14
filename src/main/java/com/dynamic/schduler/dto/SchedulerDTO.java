package com.dynamic.schduler.dto;

import java.time.LocalDateTime;

import com.dynamic.schduler.enums.FrequencyType;
import com.dynamic.schduler.enums.SchedulerStatus;
import com.dynamic.schduler.enums.TaskType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SchedulerDTO {
    
    private Long id;
    
    @NotBlank(message = "Scheduler name is required")
    @Size(min = 3, max = 255, message = "Name must be between 3 and 255 characters")
    private String name;
    
    private String description;
    
    @NotNull(message = "Task type is required")
    private TaskType taskType;
    
    private SchedulerStatus status;
    
    @NotNull(message = "Start date/time is required")
    @FutureOrPresent(message = "Start date/time must be in the present or future")
    private LocalDateTime startDateTime;
    
    private LocalDateTime endDateTime;
    
    @NotNull(message = "Frequency type is required")
    private FrequencyType frequencyType;
    
    @Positive(message = "Frequency value must be greater than 0")
    private Integer frequencyValue;
    
    private String cronExpression;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private String createdBy;
    
    private String updatedBy;
}
