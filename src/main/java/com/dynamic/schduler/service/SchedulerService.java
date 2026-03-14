package com.dynamic.schduler.service;

import java.util.List;

import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dynamic.schduler.dto.SchedulerDTO;
import com.dynamic.schduler.dto.SchedulerExecutionDTO;
import com.dynamic.schduler.enums.SchedulerStatus;

public interface SchedulerService {
	SchedulerDTO createScheduler(SchedulerDTO dto) throws SchedulerException;

	SchedulerDTO updateScheduler(Long id, SchedulerDTO dto) throws SchedulerException;

	SchedulerDTO getScheduler(Long id) throws SchedulerException;

	void deleteScheduler(Long id) throws SchedulerException;

	Page<SchedulerDTO> getAllSchedulers(Pageable pageable);

	List<SchedulerDTO> getSchedulersByStatus(SchedulerStatus status);

	// Control Operations
	void startScheduler(Long id) throws SchedulerException;

	void stopScheduler(Long id) throws SchedulerException;

	void pauseScheduler(Long id, String reason) throws SchedulerException;

	void resumeScheduler(Long id) throws SchedulerException;

	// Execution Tracking
	Page<SchedulerExecutionDTO> getExecutionHistory(Long schedulerId, Pageable pageable);

	SchedulerExecutionDTO getLatestExecution(Long schedulerId);

	// Validation
	boolean validateScheduler(SchedulerDTO dto);

	boolean validateCronExpression(String cron);
}
