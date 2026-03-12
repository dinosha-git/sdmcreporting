package com.leco.sdmc.model;

public class CronJobDefinitionModel {
	
	
    @Override
	public String toString() {
		return "{cronExpression:" + cronExpression + ", task:" + task + "}";
	}

	String cronExpression;
	Runnable task;

	public String getCronExpression() {
		return cronExpression;
	}
	public void setCronExpression(String cronExpression) {
		this.cronExpression = cronExpression;
	}
	public Runnable getTask() {
		return task;
	}
	public void setTask(Runnable task) {
		this.task = task;
	}
   
}
