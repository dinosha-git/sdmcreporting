package com.leco.sdmc.QueueModel;

import java.util.List;

import com.leco.sdmc.model.MeterStatusUpdateDataModel;

public class MeterStatusQueueModel {
	
	List<MeterStatusUpdateDataModel> amiDataArray;
	String tableName;
	
	public List<MeterStatusUpdateDataModel> getAmiDataArray() {
		return amiDataArray;
	}
	public void setAmiDataArray(List<MeterStatusUpdateDataModel> amiDataArray) {
		this.amiDataArray = amiDataArray;
	}
	public String getTableName() {
		return tableName;
	}
	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

}
