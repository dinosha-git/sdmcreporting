package com.leco.sdmc.DayBillingModel;

public class MeterInfoDto {
	
	String meterSerial;
	boolean isDataAvailable;
	boolean isPrimarySerial;
	
	public boolean isPrimarySerial() {
		return isPrimarySerial;
	}
	public void setPrimarySerial(boolean isPrimarySerial) {
		this.isPrimarySerial = isPrimarySerial;
	}
	public String getMeterSerial() {
		return meterSerial;
	}
	public void setMeterSerial(String meterSerial) {
		this.meterSerial = meterSerial;
	}
	public boolean isDataAvailable() {
		return isDataAvailable;
	}
	public void setDataAvailable(boolean isDataAvailable) {
		this.isDataAvailable = isDataAvailable;
	}
	
}
