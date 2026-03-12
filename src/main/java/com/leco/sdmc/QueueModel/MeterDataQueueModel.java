package com.leco.sdmc.QueueModel;

import java.util.List;

import com.leco.sdmc.model.AmiDataModel;


public class MeterDataQueueModel {
	
	List<AmiDataModel> amiDataArray;
	String tableName;
	
	public List<AmiDataModel> getAmiDataArray() {
		return amiDataArray;
	}
	public void setAmiDataArray(List<AmiDataModel> amiDataArray) {
		this.amiDataArray = amiDataArray;
	}
	public String getTableName() {
		return tableName;
	}
	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

}
