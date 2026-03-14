package com.dynamic.schduler.task;

import org.springframework.stereotype.Component;

import com.dynamic.schduler.model.SchedulerInfo;

@Component("LOG_TASK")
public class LogTask implements SchedulerTask {

    @Override
    public String execute(SchedulerInfo scheduler) {
        System.out.println("Executing LOG task for scheduler: " + scheduler.getId());
        return "Log task executed successfully";
    }
}
