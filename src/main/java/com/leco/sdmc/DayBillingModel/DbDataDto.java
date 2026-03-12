package com.leco.sdmc.DayBillingModel;

public class DbDataDto {
	
	String date;
	String time;
	Float importTotal;
	Float exportTotal;
	Float demand;
	
	public Float getDemand() {
		return demand;
	}
	public void setDemand(Float demand) {
		this.demand = demand;
	}
	public String getDate() {
		return date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public Float getImportTotal() {
		return importTotal;
	}
	public void setImportTotal(Float importTotal) {
		this.importTotal = importTotal;
	}
	public Float getExportTotal() {
		return exportTotal;
	}
	public void setExportTotal(Float exportTotal) {
		this.exportTotal = exportTotal;
	}
	
	
	@Override
	public String toString() {
		return "{date:" + date + ", time:" + time + ", importTotal:" + importTotal + ", exportTotal:" + exportTotal
				+ ", demand:" + demand + "}";
	}

}
