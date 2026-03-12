package com.leco.sdmc.model;

import java.util.List;

public class DetailedMeterReqModel {
	
	List<String> meterSerials;
	String dispatchedDate;

	public List<String> getMeterSerials() {
		return meterSerials;
	}
	public void setMeterSerials(List<String> meterSerials) {
		this.meterSerials = meterSerials;
	}
	public String getDispatchedDate() {
		return dispatchedDate;
	}
	public void setDispatchedDate(String dispatchedDate) {
		this.dispatchedDate = dispatchedDate;
	}
}
