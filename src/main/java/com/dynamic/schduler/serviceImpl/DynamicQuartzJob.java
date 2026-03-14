package com.dynamic.schduler.serviceImpl;

import java.time.LocalDateTime;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dynamic.schduler.enums.ExecutionStatus;
import com.dynamic.schduler.model.SchedulerExecution;
import com.dynamic.schduler.model.SchedulerInfo;
import com.dynamic.schduler.repositories.SchedulerExecutionRepository;
import com.dynamic.schduler.repositories.SchedulerRepository;
import com.dynamic.schduler.task.TaskFactory;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DynamicQuartzJob implements Job {
	@Autowired
	private SchedulerRepository schedulerRepository;

	@Autowired
	private SchedulerExecutionRepository executionRepository;

	@Autowired
	private TaskFactory taskFactory;

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		Long schedulerId = (Long) context.getJobDetail().getJobDataMap().get("SCHEDULER_ID");
		String taskType = (String) context.getJobDetail().getJobDataMap().get("TASK_TYPE");

		log.info("Executing job for scheduler id: {} with task type: {}", schedulerId, taskType);

		SchedulerInfo scheduler = schedulerRepository.findById(schedulerId).orElse(null);

		if (scheduler == null) {
			log.warn("Scheduler not found with id: {}", schedulerId);
			throw new JobExecutionException("Scheduler not found");
		}
		log.info("=================================================");
		log.info("Quartz Job Started");
		log.info("SchedulerId: {}", schedulerId);
		log.info("TaskType: {}", taskType);
		log.info("Execution Time: {}", LocalDateTime.now());
		log.info("=================================================");

		if (scheduler.getEndDateTime() != null && LocalDateTime.now().isAfter(scheduler.getEndDateTime())) {
			log.info("Scheduler end date has passed. Stopping scheduler id: {}", schedulerId);
			try {

			} catch (Exception e) {
				log.error("Error stopping scheduler", e);
			}
			return;
		}

		SchedulerExecution execution = SchedulerExecution.builder().schedulerId(schedulerId)
				.executionStartTime(LocalDateTime.now()).status(ExecutionStatus.RUNNING).build();

		executionRepository.save(execution);

		long startTime = System.currentTimeMillis();
		try {
			String result = taskFactory.getTask(taskType).execute(scheduler);

			long duration = System.currentTimeMillis() - startTime;

			execution.setExecutionEndTime(LocalDateTime.now());
			execution.setStatus(ExecutionStatus.SUCCESS);
			execution.setResult(result);
			execution.setDurationMs(duration);

			log.info("Job executed successfully. Duration: {}ms", duration);
		} catch (Exception e) {
			long duration = System.currentTimeMillis() - startTime;

			execution.setExecutionEndTime(LocalDateTime.now());
			execution.setStatus(ExecutionStatus.FAILED);
			execution.setErrorMessage(e.getMessage());
			execution.setDurationMs(duration);

			log.error("Job execution failed", e);
			throw new JobExecutionException(e);
		} finally {
			executionRepository.save(execution);
		}
	}
}
