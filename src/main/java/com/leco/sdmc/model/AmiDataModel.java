package com.leco.sdmc.model;

import org.json.JSONObject;

public class AmiDataModel {
	
    
	String status;
	String subTypeId;
	String obis;
	String nodeType;
    String category;
    String hasEbilling;
    String hasExport;
    String branch;
    String depot;
    String substationId;
    String serial;
    String customerRef;
    String ipAdress;
    String poleId;
	JSONObject reqData;
    
	
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getSubTypeId() {
		return subTypeId;
	}
	public void setSubTypeId(String subTypeId) {
		this.subTypeId = subTypeId;
	}
	public String getObis() {
		return obis;
	}
	public void setObis(String obis) {
		this.obis = obis;
	}
	public String getNodeType() {
		return nodeType;
	}
	public void setNodeType(String nodeType) {
		this.nodeType = nodeType;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getHasEbilling() {
		return hasEbilling;
	}
	public void setHasEbilling(String hasEbilling) {
		this.hasEbilling = hasEbilling;
	}
	public String getHasExport() {
		return hasExport;
	}
	public void setHasExport(String hasExport) {
		this.hasExport = hasExport;
	}
	public String getBranch() {
		return branch;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	public String getDepot() {
		return depot;
	}
	public void setDepot(String depot) {
		this.depot = depot;
	}
	public String getSubstationId() {
		return substationId;
	}
	public void setSubstationId(String substationId) {
		this.substationId = substationId;
	}
	public String getSerial() {
		return serial;
	}
	public void setSerial(String serial) {
		this.serial = serial;
	}
	public String getCustomerRef() {
		return customerRef;
	}
	public void setCustomerRef(String customerRef) {
		this.customerRef = customerRef;
	}
	public String getIpAdress() {
		return ipAdress;
	}
	public void setIpAdress(String ipAdress) {
		this.ipAdress = ipAdress;
	}
	public String getPoleId() {
		return poleId;
	}
	public void setPoleId(String poleId) {
		this.poleId = poleId;
	}
	public JSONObject getReqData() {
		return reqData;
	}
	public void setReqData(JSONObject reqData) {
		this.reqData = reqData;
	}
	
	
	
	@Override
	public String toString() {
		return "{status:" + status + ", subTypeId:" + subTypeId + ", obis:" + obis + ", nodeType:" + nodeType
				+ ", category:" + category + ", hasEbilling:" + hasEbilling + ", hasExport:" + hasExport + ", branch:"
				+ branch + ", depot:" + depot + ", substationId:" + substationId + ", serial:" + serial
				+ ", customerRef:" + customerRef + ", ipAdress:" + ipAdress + ", poleId:" + poleId + ", reqData:"
				+ reqData + "}";
	}
	
	
	
	
	
	
	
	
}