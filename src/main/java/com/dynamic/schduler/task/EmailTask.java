package com.dynamic.schduler.task;

import org.springframework.stereotype.Component;

import com.dynamic.schduler.model.SchedulerInfo;

@Component("EMAIL")
public class EmailTask implements SchedulerTask{

	@Override
	public String execute(SchedulerInfo scheduler) {
		 System.out.println("Sending email...");
			return "Email sent successfully";
		}

}


