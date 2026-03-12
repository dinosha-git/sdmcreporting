package com.leco.sdmc.DayBillingModel;

import java.util.List;

public class DailyBillingResponseDto {
	
	int status;
	String category;
	List<DayBillingReadingsDto> meterReadings;
	List<DayBillingReadingsDto> secondaryMeterReadings;
	List<MeterInfoDto> meterSerials;
	
	public List<DayBillingReadingsDto> getSecondaryMeterReadings() {
		return secondaryMeterReadings;
	}
	public void setSecondaryMeterReadings(List<DayBillingReadingsDto> secondaryMeterReadings) {
		this.secondaryMeterReadings = secondaryMeterReadings;
	}
	public List<MeterInfoDto> getMeterSerials() {
		return meterSerials;
	}
	public void setMeterSerials(List<MeterInfoDto> meterSerials) {
		this.meterSerials = meterSerials;
	}
	public int getStatus() {
		return status;
	}
	public void setStatus(int status) {
		this.status = status;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public List<DayBillingReadingsDto> getMeterReadings() {
		return meterReadings;
	}
	public void setMeterReadings(List<DayBillingReadingsDto> meterReadings) {
		this.meterReadings = meterReadings;
	}
}
