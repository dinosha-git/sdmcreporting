package com.leco.sdmc.DayBillingModel;

public class OracleAccountDataModel {
	
	String accountNo;
	String meterId;
	String genMeterId;
	boolean isBulk;
	boolean isSuccess;
	
	public String getGenMeterId() {
		return genMeterId;
	}
	public void setGenMeterId(String genMeterId) {
		this.genMeterId = genMeterId;
	}
	public boolean isBulk() {
		return isBulk;
	}
	public void setBulk(boolean isBulk) {
		this.isBulk = isBulk;
	}
	public boolean isSuccess() {
		return isSuccess;
	}
	public void setSuccess(boolean isSuccess) {
		this.isSuccess = isSuccess;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getMeterId() {
		return meterId;
	}
	public void setMeterId(String meterId) {
		this.meterId = meterId;
	}

}
