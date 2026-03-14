package com.dynamic.schduler.task;

import com.dynamic.schduler.model.SchedulerInfo;

public interface SchedulerTask {
	String execute(SchedulerInfo scheduler);
}
