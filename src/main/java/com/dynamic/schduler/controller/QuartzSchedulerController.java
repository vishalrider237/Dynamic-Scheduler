package com.dynamic.schduler.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dynamic.schduler.dto.ApiResponse;
import com.dynamic.schduler.dto.SchedulerDTO;
import com.dynamic.schduler.dto.SchedulerExecutionDTO;
import com.dynamic.schduler.enums.SchedulerStatus;
import com.dynamic.schduler.service.SchedulerService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/schedulers")
@Slf4j
public class QuartzSchedulerController {

	@Autowired
	private SchedulerService schedulerService;

	@PostMapping
	public ResponseEntity<ApiResponse<SchedulerDTO>> createScheduler(@Valid @RequestBody SchedulerDTO schedulerDTO,
			BindingResult bindingResult) {

		log.info("Creating new scheduler: {}", schedulerDTO.getName());

		if (bindingResult.hasErrors()) {
			String errors = bindingResult.getFieldErrors().stream()
					.map(error -> error.getField() + ": " + error.getDefaultMessage())
					.reduce((e1, e2) -> e1 + "; " + e2).orElse("Validation failed");

			return ResponseEntity.badRequest().body(new ApiResponse<>(false, errors, null));
		}

		try {
			SchedulerDTO created = schedulerService.createScheduler(schedulerDTO);
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(new ApiResponse<>(true, "Scheduler created successfully", created));
		} catch (Exception e) {
			log.error("Error creating scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<SchedulerDTO>> getScheduler(@PathVariable Long id) {
		try {
			SchedulerDTO scheduler = schedulerService.getScheduler(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Success", scheduler));
		} catch (Exception e) {
			log.error("Error fetching scheduler", e);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@GetMapping
	public ResponseEntity<ApiResponse<Page<SchedulerDTO>>> getAllSchedulers(
			@PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

		Page<SchedulerDTO> schedulers = schedulerService.getAllSchedulers(pageable);
		return ResponseEntity.ok(new ApiResponse<>(true, "Success", schedulers));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<SchedulerDTO>> updateScheduler(@PathVariable Long id,
			@Valid @RequestBody SchedulerDTO schedulerDTO, BindingResult bindingResult) {

		log.info("Updating scheduler with id: {}", id);

		if (bindingResult.hasErrors()) {
			String errors = bindingResult.getFieldErrors().stream()
					.map(error -> error.getField() + ": " + error.getDefaultMessage())
					.reduce((e1, e2) -> e1 + "; " + e2).orElse("Validation failed");

			return ResponseEntity.badRequest().body(new ApiResponse<>(false, errors, null));
		}

		try {
			SchedulerDTO updated = schedulerService.updateScheduler(id, schedulerDTO);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler updated successfully", updated));
		} catch (Exception e) {
			log.error("Error updating scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteScheduler(@PathVariable Long id) {
		log.info("Deleting scheduler with id: {}", id);

		try {
			schedulerService.deleteScheduler(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler deleted successfully", null));
		} catch (Exception e) {
			log.error("Error deleting scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@PutMapping("/{id}/start")
	public ResponseEntity<ApiResponse<String>> startScheduler(@PathVariable Long id) {
		log.info("Starting scheduler with id: {}", id);

		try {
			schedulerService.startScheduler(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler started successfully", null));
		} catch (Exception e) {
			log.error("Error starting scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@PutMapping("/{id}/stop")
	public ResponseEntity<ApiResponse<String>> stopScheduler(@PathVariable Long id) {
		log.info("Stopping scheduler with id: {}", id);

		try {
			schedulerService.stopScheduler(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler stopped successfully", null));
		} catch (Exception e) {
			log.error("Error stopping scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@PutMapping("/{id}/pause")
	public ResponseEntity<ApiResponse<String>> pauseScheduler(@PathVariable Long id,
			@RequestParam(required = false) String reason) {

		log.info("Pausing scheduler with id: {}", id);

		try {
			schedulerService.pauseScheduler(id, reason);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler paused successfully", null));
		} catch (Exception e) {
			log.error("Error pausing scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@PutMapping("/{id}/resume")
	public ResponseEntity<ApiResponse<String>> resumeScheduler(@PathVariable Long id) {
		log.info("Resuming scheduler with id: {}", id);

		try {
			schedulerService.resumeScheduler(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Scheduler resumed successfully", null));
		} catch (Exception e) {
			log.error("Error resuming scheduler", e);
			return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@GetMapping("/status/{status}")
	public ResponseEntity<ApiResponse<List<SchedulerDTO>>> getSchedulersByStatus(@PathVariable SchedulerStatus status) {

		List<SchedulerDTO> schedulers = schedulerService.getSchedulersByStatus(status);
		return ResponseEntity.ok(new ApiResponse<>(true, "Success", schedulers));
	}

	@GetMapping("/{id}/executions")
	public ResponseEntity<ApiResponse<Page<SchedulerExecutionDTO>>> getExecutionHistory(@PathVariable Long id,
			@PageableDefault(size = 20, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

		try {
			Page<SchedulerExecutionDTO> executions = schedulerService.getExecutionHistory(id, pageable);
			return ResponseEntity.ok(new ApiResponse<>(true, "Success", executions));
		} catch (Exception e) {
			log.error("Error fetching execution history", e);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@GetMapping("/{id}/executions/latest")
	public ResponseEntity<ApiResponse<SchedulerExecutionDTO>> getLatestExecution(@PathVariable Long id) {

		try {
			SchedulerExecutionDTO execution = schedulerService.getLatestExecution(id);
			return ResponseEntity.ok(new ApiResponse<>(true, "Success", execution));
		} catch (Exception e) {
			log.error("Error fetching latest execution", e);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, e.getMessage(), null));
		}
	}

	@PostMapping("/validate-cron")
	public ResponseEntity<ApiResponse<Boolean>> validateCron(@RequestParam String cronExpression) {

		boolean isValid = schedulerService.validateCronExpression(cronExpression);
		return ResponseEntity.ok(new ApiResponse<>(true, "Success", isValid));
	}
}
