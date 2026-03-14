package com.dynamic.schduler.task;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class TaskFactory {
    
    private final Map<String, SchedulerTask> tasks = new ConcurrentHashMap<>();
    
    public TaskFactory(Map<String, SchedulerTask> taskMap) {
        taskMap.forEach((name, task) -> tasks.put(name, task));
    }
    
    public SchedulerTask getTask(String taskType) {
        SchedulerTask task = tasks.get(taskType);
        if (task == null) {
            throw new IllegalArgumentException("Unknown task type: " + taskType);
        }
        return task;
    }
    
    public void registerTask(String taskType, SchedulerTask task) {
        tasks.put(taskType, task);
    }
}
