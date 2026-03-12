package com.leco.sdmc.model;

public class MeterStatusUpdateDataModel {
	
	String serial;
	String prevMeterStatus;
	String updatedTime;
	String currentTime;
	
	public String getSerial() {
		return serial;
	}
	public void setSerial(String serial) {
		this.serial = serial;
	}
	public String getPrevMeterStatus() {
		return prevMeterStatus;
	}
	public void setPrevMeterStatus(String prevMeterStatus) {
		this.prevMeterStatus = prevMeterStatus;
	}
	public String getUpdatedTime() {
		return updatedTime;
	}
	public void setUpdatedTime(String updatedTime) {
		this.updatedTime = updatedTime;
	}
	public String getCurrentTime() {
		return currentTime;
	}
	public void setCurrentTime(String currentTime) {
		this.currentTime = currentTime;
	}

}
