package com.leco.sdmc.DayBillingModel;

import java.util.List;

public class DayBillingReadingsDto {
	
	String readDate;
	String readTime;
	String meterID;
	String category;
	List<DayBillingDataDto> meterDataDTOs;
	
	public String getReadDate() {
		return readDate;
	}
	public void setReadDate(String readDate) {
		this.readDate = readDate;
	}
	public String getReadTime() {
		return readTime;
	}
	public void setReadTime(String readTime) {
		this.readTime = readTime;
	}
	public String getMeterID() {
		return meterID;
	}
	public void setMeterID(String meterID) {
		this.meterID = meterID;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public List<DayBillingDataDto> getMeterDataDTOs() {
		return meterDataDTOs;
	}
	public void setMeterDataDTOs(List<DayBillingDataDto> meterDataDTOs) {
		this.meterDataDTOs = meterDataDTOs;
	}

}
