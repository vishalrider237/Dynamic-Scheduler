package com.dynamic.schduler.task;

import org.springframework.stereotype.Component;

import com.dynamic.schduler.model.SchedulerInfo;

@Component("DATA_SYNC")
public class DataSyncTask implements SchedulerTask {

	@Override
	public String execute(SchedulerInfo scheduler) {
		System.out.println("Syncing data...");
		return "Data sync completed";
	}
}