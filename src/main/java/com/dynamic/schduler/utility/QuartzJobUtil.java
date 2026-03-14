package com.dynamic.schduler.utility;

import java.util.Date;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.stereotype.Component;

import com.dynamic.schduler.dto.SchedulerDTO;
import com.dynamic.schduler.serviceImpl.DynamicQuartzJob;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class QuartzJobUtil {
	public JobDetail createJobDetail(Long schedulerId, SchedulerDTO dto, String jobName, String jobGroup) {

		JobDataMap jobDataMap = new JobDataMap();
		jobDataMap.put("SCHEDULER_ID", schedulerId);
		jobDataMap.put("TASK_TYPE", dto.getTaskType().name());

		JobDetail jobDetail = JobBuilder.newJob(DynamicQuartzJob.class).withIdentity(jobName, jobGroup)
				.withDescription(dto.getDescription()).usingJobData(jobDataMap).storeDurably().build();

		log.info("Quartz JobDetail created | JobKey: {}", jobDetail.getKey());

		return jobDetail;
	}

	public Trigger createTrigger(SchedulerDTO dto, JobDetail jobDetail, String triggerName, String triggerGroup) {

		Date startTime = java.sql.Timestamp.valueOf(dto.getStartDateTime());
		Date endTime = dto.getEndDateTime() != null ? java.sql.Timestamp.valueOf(dto.getEndDateTime()) : null;

		TriggerBuilder<Trigger> triggerBuilder = TriggerBuilder.newTrigger().withIdentity(triggerName, triggerGroup)
				.forJob(jobDetail).startAt(startTime);

		if (endTime != null) {
			triggerBuilder.endAt(endTime);
		}

		switch (dto.getFrequencyType()) {

		case ONCE:
			return triggerBuilder
					.withSchedule(SimpleScheduleBuilder.simpleSchedule().withMisfireHandlingInstructionFireNow())
					.build();

		case HOURLY:
			return triggerBuilder
					.withSchedule(SimpleScheduleBuilder.simpleSchedule().withIntervalInHours(dto.getFrequencyValue())
							.repeatForever().withMisfireHandlingInstructionFireNow())
					.build();

		case DAILY:
			return triggerBuilder.withSchedule(
					SimpleScheduleBuilder.simpleSchedule().withIntervalInHours(24 * dto.getFrequencyValue())
							.repeatForever().withMisfireHandlingInstructionFireNow())
					.build();

		case WEEKLY:
			return triggerBuilder.withSchedule(
					SimpleScheduleBuilder.simpleSchedule().withIntervalInHours(7 * 24 * dto.getFrequencyValue())
							.repeatForever().withMisfireHandlingInstructionFireNow())
					.build();

		case MONTHLY:
			return triggerBuilder.withSchedule(
					SimpleScheduleBuilder.simpleSchedule().withIntervalInHours(30 * 24 * dto.getFrequencyValue())
							.repeatForever().withMisfireHandlingInstructionFireNow())
					.build();

		case CUSTOM:
			return triggerBuilder.withSchedule(CronScheduleBuilder.cronSchedule(dto.getCronExpression())
					.withMisfireHandlingInstructionFireAndProceed()).build();

		default:
			throw new IllegalArgumentException("Unknown frequency type: " + dto.getFrequencyType());
		}
	}
}
