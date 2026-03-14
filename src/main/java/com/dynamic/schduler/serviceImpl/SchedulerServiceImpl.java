package com.dynamic.schduler.serviceImpl;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.quartz.CronExpression;
import com.dynamic.schduler.dto.SchedulerDTO;
import com.dynamic.schduler.dto.SchedulerExecutionDTO;
import com.dynamic.schduler.enums.FrequencyType;
import com.dynamic.schduler.enums.SchedulerStatus;
import com.dynamic.schduler.model.SchedulerExecution;
import com.dynamic.schduler.model.SchedulerInfo;
import com.dynamic.schduler.repositories.SchedulerExecutionRepository;
import com.dynamic.schduler.repositories.SchedulerRepository;
import com.dynamic.schduler.service.SchedulerService;
import com.dynamic.schduler.utility.QuartzJobUtil;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SchedulerServiceImpl implements SchedulerService {
	private final SchedulerRepository schedulerRepository;
	private final SchedulerExecutionRepository executionRepository;
	private final Scheduler quartzScheduler;
	private final ModelMapper modelMapper;
	private final QuartzJobUtil quartzJobUtil;

	@Autowired
	public SchedulerServiceImpl(SchedulerRepository schedulerRepository,
			SchedulerExecutionRepository executionRepository, Scheduler quartzScheduler, ModelMapper modelMapper,
			QuartzJobUtil quartzJobUtil) {
		this.schedulerRepository = schedulerRepository;
		this.executionRepository = executionRepository;
		this.quartzScheduler = quartzScheduler;
		this.modelMapper = modelMapper;
		this.quartzJobUtil = quartzJobUtil;
	}

	@Override
	@Transactional
	public SchedulerDTO createScheduler(SchedulerDTO dto) throws SchedulerException {

		if (!validateScheduler(dto)) {
			throw new SchedulerException("Invalid scheduler configuration");
		}

		if (schedulerRepository.findByName(dto.getName()).isPresent()) {
			throw new SchedulerException("Scheduler with name already exists: " + dto.getName());
		}

		try {
			SchedulerInfo scheduler = modelMapper.map(dto, SchedulerInfo.class);

			scheduler.setStatus(SchedulerStatus.ACTIVE);
			scheduler.setCreatedAt(LocalDateTime.now());
			scheduler.setUpdatedAt(LocalDateTime.now());

			String jobName = "JOB_" + System.currentTimeMillis();
			String jobGroup = "SCHEDULER_JOBS";
			String triggerName = "TRIGGER_" + System.currentTimeMillis();
			String triggerGroup = "SCHEDULER_TRIGGERS";

			scheduler.setQuartzJobName(jobName);
			scheduler.setQuartzJobGroup(jobGroup);
			scheduler.setQuartzTriggerName(triggerName);
			scheduler.setQuartzTriggerGroup(triggerGroup);

			SchedulerInfo savedScheduler = schedulerRepository.save(scheduler);

			Long schedulerId = savedScheduler.getId();
			log.info("Scheduler created with ID: {}", schedulerId);

			JobDetail jobDetail = quartzJobUtil.createJobDetail(schedulerId, dto, jobName, jobGroup);

			Trigger trigger = quartzJobUtil.createTrigger(dto, jobDetail, triggerName, triggerGroup);

			quartzScheduler.scheduleJob(jobDetail, trigger);

			return modelMapper.map(savedScheduler, SchedulerDTO.class);
		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to create scheduler: " + e.getMessage());
		}
	}

	@Override
	@Transactional
	public SchedulerDTO updateScheduler(Long id, SchedulerDTO dto) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		if (!validateScheduler(dto)) {
			throw new SchedulerException("Invalid scheduler configuration");
		}

		try {

			quartzScheduler.unscheduleJob(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			quartzScheduler
					.deleteJob(org.quartz.JobKey.jobKey(scheduler.getQuartzJobName(), scheduler.getQuartzJobGroup()));

			String jobName = "JOB_" + System.currentTimeMillis();
			String jobGroup = "SCHEDULER_JOBS";
			String triggerName = "TRIGGER_" + System.currentTimeMillis();
			String triggerGroup = "SCHEDULER_TRIGGERS";

			JobDetail jobDetail = quartzJobUtil.createJobDetail(id, dto, jobName, jobGroup);

			Trigger trigger = quartzJobUtil.createTrigger(dto, jobDetail, triggerName, triggerGroup);

			quartzScheduler.scheduleJob(jobDetail, trigger);

			scheduler.setName(dto.getName());
			scheduler.setDescription(dto.getDescription());
			scheduler.setTaskType(dto.getTaskType());
			scheduler.setStartDateTime(dto.getStartDateTime());
			scheduler.setEndDateTime(dto.getEndDateTime());
			scheduler.setFrequencyType(dto.getFrequencyType());
			scheduler.setFrequencyValue(dto.getFrequencyValue());
			scheduler.setCronExpression(dto.getCronExpression());
			scheduler.setQuartzJobName(jobDetail.getKey().getName());
			scheduler.setQuartzJobGroup(jobDetail.getKey().getGroup());
			scheduler.setQuartzTriggerName(trigger.getKey().getName());
			scheduler.setQuartzTriggerGroup(trigger.getKey().getGroup());
			scheduler.setUpdatedAt(LocalDateTime.now());

			SchedulerInfo updated = schedulerRepository.save(scheduler);

			return modelMapper.map(updated, SchedulerDTO.class);
		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to update scheduler: " + e.getMessage());
		}
	}

	@Override
	public SchedulerDTO getScheduler(Long id) throws SchedulerException {
		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));
		return modelMapper.map(scheduler, SchedulerDTO.class);
	}

	@Override
	@Transactional
	public void deleteScheduler(Long id) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		if (scheduler.getStatus() == SchedulerStatus.ACTIVE || scheduler.getStatus() == SchedulerStatus.PAUSED) {
			throw new SchedulerException("Cannot delete an active or paused scheduler");
		}

		try {

			quartzScheduler.unscheduleJob(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			quartzScheduler
					.deleteJob(org.quartz.JobKey.jobKey(scheduler.getQuartzJobName(), scheduler.getQuartzJobGroup()));

			schedulerRepository.deleteById(id);

		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to delete scheduler: " + e.getMessage());
		}
	}

	@Override
	public Page<SchedulerDTO> getAllSchedulers(Pageable pageable) {
		return schedulerRepository.findAll(pageable).map(scheduler -> modelMapper.map(scheduler, SchedulerDTO.class));
	}

	@Override
	public List<SchedulerDTO> getSchedulersByStatus(SchedulerStatus status) {
		return schedulerRepository.findByStatus(status).stream()
				.map(scheduler -> modelMapper.map(scheduler, SchedulerDTO.class)).collect(Collectors.toList());
	}

	@Override
	@Transactional
	public void startScheduler(Long id) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		if (scheduler.getStatus() == SchedulerStatus.ACTIVE) {
			throw new SchedulerException("Scheduler is already active");
		}

		try {

			quartzScheduler.resumeTrigger(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			scheduler.setStatus(SchedulerStatus.ACTIVE);
			schedulerRepository.save(scheduler);

		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to start scheduler: " + e.getMessage());
		}
	}

	@Override
	@Transactional
	public void stopScheduler(Long id) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		try {

			quartzScheduler.unscheduleJob(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			scheduler.setStatus(SchedulerStatus.INACTIVE);
			schedulerRepository.save(scheduler);

		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to stop scheduler: " + e.getMessage());
		}
	}

	@Override
	@Transactional
	public void pauseScheduler(Long id, String reason) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		if (scheduler.getStatus() != SchedulerStatus.ACTIVE) {
			throw new SchedulerException("Only active schedulers can be paused");
		}

		try {
			// Pause trigger in Quartz
			quartzScheduler.pauseTrigger(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			scheduler.setStatus(SchedulerStatus.PAUSED);
			schedulerRepository.save(scheduler);

		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to pause scheduler: " + e.getMessage());
		}
	}

	@Override
	@Transactional
	public void resumeScheduler(Long id) throws SchedulerException {

		SchedulerInfo scheduler = schedulerRepository.findById(id)
				.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + id));

		if (scheduler.getStatus() != SchedulerStatus.PAUSED) {
			throw new SchedulerException("Only paused schedulers can be resumed");
		}

		try {

			quartzScheduler.resumeTrigger(org.quartz.TriggerKey.triggerKey(scheduler.getQuartzTriggerName(),
					scheduler.getQuartzTriggerGroup()));

			scheduler.setStatus(SchedulerStatus.ACTIVE);
			schedulerRepository.save(scheduler);

		} catch (SchedulerException e) {

			throw new SchedulerException("Failed to resume scheduler: " + e.getMessage());
		}
	}

	@Override
	public Page<SchedulerExecutionDTO> getExecutionHistory(Long schedulerId, Pageable pageable) {
		try {
			schedulerRepository.findById(schedulerId)
					.orElseThrow(() -> new SchedulerException("Scheduler not found with id: " + schedulerId));
		} catch (SchedulerException e) {

			e.printStackTrace();
		}

		return executionRepository.findBySchedulerId(schedulerId, pageable)
				.map(execution -> modelMapper.map(execution, SchedulerExecutionDTO.class));
	}

	@Override
	public SchedulerExecutionDTO getLatestExecution(Long schedulerId) {
		List<SchedulerExecution> executions = executionRepository.findBySchedulerIdOrderByCreatedAtDesc(schedulerId);

		if (executions.isEmpty()) {
			return null;
		}

		return modelMapper.map(executions.get(0), SchedulerExecutionDTO.class);
	}

	@Override
	public boolean validateScheduler(SchedulerDTO dto) {
		if (dto.getName() == null || dto.getName().trim().isEmpty()) {
			return false;
		}

		if (dto.getStartDateTime() == null) {
			return false;
		}

		if (dto.getFrequencyType() == null) {
			return false;
		}

		if (dto.getFrequencyType() != FrequencyType.ONCE && dto.getFrequencyType() != FrequencyType.CUSTOM
				&& (dto.getFrequencyValue() == null || dto.getFrequencyValue() <= 0)) {
			return false;
		}

		if (dto.getFrequencyType() == FrequencyType.CUSTOM) {
			if (dto.getCronExpression() == null || dto.getCronExpression().trim().isEmpty()) {
				return false;
			}
			if (!validateCronExpression(dto.getCronExpression())) {
				return false;
			}
		}

		if (dto.getEndDateTime() != null && dto.getEndDateTime().isBefore(dto.getStartDateTime())) {
			return false;
		}

		return true;
	}

	@Override
	public boolean validateCronExpression(String cron) {
		try {
			try {
				new CronExpression(cron);
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return true;
		} catch (IllegalArgumentException e) {

			return false;
		}
	}
}
