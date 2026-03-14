package com.dynamic.schduler.task;

import org.springframework.stereotype.Component;

import com.dynamic.schduler.model.SchedulerInfo;

@Component("REPORT")
public class ReportGenerationTask implements SchedulerTask {

	@Override
	public String execute(SchedulerInfo scheduler) {
		// Your report generation logic here
		System.out.println("Generating report...");
		return "Report generated successfully";
	}
}
