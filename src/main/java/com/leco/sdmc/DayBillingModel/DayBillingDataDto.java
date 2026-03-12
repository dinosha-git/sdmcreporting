package com.leco.sdmc.DayBillingModel;

public class DayBillingDataDto {
	
	String reading;
	String dayEnergy;
	String bandmap;
	boolean isEstimated;
	String meterBandMapSequence;
	String meterIndex;
	String category;
	
	public boolean isEstimated() {
		return isEstimated;
	}
	public void setEstimated(boolean isEstimated) {
		this.isEstimated = isEstimated;
	}
	public String getDayEnergy() {
		return dayEnergy;
	}
	public void setDayEnergy(String dayEnergy) {
		this.dayEnergy = dayEnergy;
	}
	public String getReading() {
		return reading;
	}
	public void setReading(String reading) {
		this.reading = reading;
	}
	public String getBandmap() {
		return bandmap;
	}
	public void setBandmap(String bandmap) {
		this.bandmap = bandmap;
	}
	public String getMeterBandMapSequence() {
		return meterBandMapSequence;
	}
	public void setMeterBandMapSequence(String meterBandMapSequence) {
		this.meterBandMapSequence = meterBandMapSequence;
	}
	public String getMeterIndex() {
		return meterIndex;
	}
	public void setMeterIndex(String meterIndex) {
		this.meterIndex = meterIndex;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	
	
}
