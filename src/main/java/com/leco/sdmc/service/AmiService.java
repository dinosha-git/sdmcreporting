package com.leco.sdmc.service;

import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.model.DetailedMeterReqModel;
import com.leco.sdmc.model.MeterStatusUpdateDataModel;
import com.leco.sdmc.util.AMIConstants;

import okhttp3.Request;
import okhttp3.Response;

@Service
@Component
public class AmiService {
	
	private static final Logger LOG = LoggerFactory.getLogger(AmiService.class);
	
	private final HttpClientService httpClient;

	@Autowired
	public AmiService(HttpClientService httpClient) {
		this.httpClient = httpClient;
	}
	
	
	int count;
	
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	
	
	//Get today date	
	private String getTodayDate() {
		final Calendar cal = Calendar.getInstance();
		//cal.add(Calendar.DAY_OF_MONTH, -1); // subtract 1 day
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	    return dateFormat.format(cal.getTime());
	}
	
	//Download historical readings
	public List<AmiDataModel> downloadHistoricalReading(int offset,int limit,String startTS,String endTS,String operationCode,String onlyFirst) throws IOException {
		
		List<AmiDataModel> historicalReadings = new ArrayList<AmiDataModel>();
		String accessToken =httpClient.getNewAccessToken();
		
		String access_url=AMIConstants.amiURL+"/api/device-mgt/power-meter-dlms/v1.0/admin/devices/readings?operationCode="+operationCode+"&startTimestamp="+startTS+"&endTimestamp="+endTS+"&offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit)+onlyFirst;

		Request request = new Request.Builder().url(access_url).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			String jsonString = response.body().string();
			JSONObject jsonObject = new JSONObject(jsonString); 
			
			count = (int) jsonObject.getInt("count"); 
			
			JSONArray meterReadingJSONArray= jsonObject.getJSONArray("meterReadings");  
			
			for (int i=0;i<meterReadingJSONArray.length();i++){  
				
				AmiDataModel dataModel = new AmiDataModel();
				
				JSONObject dataJSONObject = meterReadingJSONArray.getJSONObject(i);
				
				//Get meter serial no
				dataModel.setSerial(dataJSONObject.optString("serial").trim());
				
				//Get the associated customer account no
				dataModel.setCustomerRef(dataJSONObject.optString("customerRef").trim());
				
				//Get the branch
				String branch="";
				for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
					if ((dataJSONObject.optString("branch")).equals(AMIConstants.branch_codes.get(code_index))){
						branch = AMIConstants.branch_names.get(code_index);
						break;
					}
				}
				dataModel.setBranch(branch);
				
				//Get the csc
				String csc="";
				for (int code_index = 0; code_index < AMIConstants.csc_codes.size(); code_index++) {
					if ((dataJSONObject.optString("depot")).equals(AMIConstants.csc_codes.get(code_index))){
						csc = AMIConstants.csc_names.get(code_index);
						break;
					}
				}
				dataModel.setDepot(csc);
				
				dataModel.setSubstationId(dataJSONObject.optString("substationId"));
				dataModel.setSubTypeId(dataJSONObject.optString("subTypeId"));
				dataModel.setNodeType(dataJSONObject.optString("nodeType"));
				dataModel.setCategory(dataJSONObject.optString("category"));
				dataModel.setHasEbilling(dataJSONObject.optString("hasEbilling"));
				dataModel.setHasExport(dataJSONObject.optString("hasExport"));
				dataModel.setReqData(dataJSONObject.optJSONObject("response"));
				
				historicalReadings.add(dataModel);
	        } 
				
		}else {
			LOG.error("Error downloading {} with http status code {}",operationCode,response.code());
		}
		response.close();	
		return historicalReadings;
	}	
	
	
	
	
	//Download profile readings
	public List<AmiDataModel> downloadProfileData(int offset,int limit,String startTS,String endTS,String obis,String subTypeUrl) throws IOException {
		
		List<AmiDataModel> profileReadings = new ArrayList<AmiDataModel>(); 
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/device-mgt/power-meter-dlms/v1.0/admin/devices/load-profiles?startTimestamp="+startTS+obis+"&endTimestamp="+endTS+"&offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit)+subTypeUrl;
		
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			String jsonString = response.body().string();
			JSONObject jsonObject = new JSONObject(jsonString); 
			
			count = (int) jsonObject.getInt("count"); 
			
			JSONArray profileJSONArray = jsonObject.getJSONArray("profileReadings");  
			
			for (int i=0;i<profileJSONArray.length();i++){  
				
				AmiDataModel dataModel = new AmiDataModel();
				
				JSONObject dataJSONObject = profileJSONArray.getJSONObject(i);
				
				//Get meter serial
				dataModel.setSerial(dataJSONObject.optString("serial").trim());
				
				//Get associated customr account no
				dataModel.setCustomerRef(dataJSONObject.optString("customerRef").trim());
				
				//Get OBIS code
				dataModel.setObis(dataJSONObject.optString("obis"));
				
				//Get branch name
				String branch="";
				for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
					if ((dataJSONObject.optString("branch")).equals(AMIConstants.branch_codes.get(code_index))){
						branch = AMIConstants.branch_names.get(code_index);
						break;
					}
				}
				dataModel.setBranch(branch);
				
				//Get csc name
				String csc="";
				for (int code_index = 0; code_index < AMIConstants.csc_codes.size(); code_index++) {
					if ((dataJSONObject.optString("depot")).equals(AMIConstants.csc_codes.get(code_index))){
						csc = AMIConstants.csc_names.get(code_index);
						break;
					}
				}
				dataModel.setDepot(csc);
				
				dataModel.setSubstationId(dataJSONObject.optString("substationId"));
				dataModel.setSubTypeId(dataJSONObject.optString("subTypeId"));
				dataModel.setNodeType(dataJSONObject.optString("nodeType"));
				dataModel.setCategory(dataJSONObject.optString("category"));
				dataModel.setHasEbilling(dataJSONObject.optString("hasEbilling"));
				dataModel.setHasExport(dataJSONObject.optString("hasExport"));
				dataModel.setReqData(dataJSONObject.optJSONObject("profileData"));
				
				profileReadings.add(dataModel);
	        } 
			
		}else {
			LOG.error("Error downloading {} profiles with http status code {}",obis,response.code());
		}
		response.close();
		return profileReadings;
	}	
	
	
	
	//Download meter inventory
	public List<AmiDataModel> meterInventoryDownload(int offset,int limit) throws IOException  {
		
		List<AmiDataModel> meterInventory = new ArrayList<AmiDataModel>(); 
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/device-mgt/power-meter-dlms/v1.0/devices?offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit)+"&sort=serial:asc";
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONObject responseJSONObject = new JSONObject(jsonString); 
			
			count = (int) responseJSONObject.optInt("count"); 
			
			JSONArray devicesJSONArray= responseJSONObject.optJSONArray("devices");  
			
			for (int i=0;i<devicesJSONArray.length();i++){  
				
				JSONObject dataJSONObject = devicesJSONArray.optJSONObject(i);
				AmiDataModel dataModel = new AmiDataModel();
				
				JSONArray propertyJSONArray= dataJSONObject.optJSONArray("properties");  
				
				String branch="";
				String csc="";		
				
				//Get meter serial no
				dataModel.setSerial(dataJSONObject.optString("deviceIdentifier"));
				
				//Get meter current status
				dataModel.setStatus(dataJSONObject.optJSONObject("enrolmentInfo").optString("status"));				
				
				//Fill data for assigned meter status details
				JSONObject otherInfoJSONObject = new JSONObject();
				otherInfoJSONObject.put("currentDate", getTodayDate());
				otherInfoJSONObject.put("prevStatus", "");
				otherInfoJSONObject.put("statusUpdatedDateTime", "");
				
				
				for (int j=0;j<propertyJSONArray.length();j++){ 
					
					JSONObject properyJSONObject = propertyJSONArray.getJSONObject(j);
					
					//Get branch name
					if (properyJSONObject.optString("name").equals("BRANCH")) {
						for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
							if ((properyJSONObject.optString("value")).equals(AMIConstants.branch_codes.get(code_index))){
								branch = AMIConstants.branch_names.get(code_index);
								break;
							}
						}
						dataModel.setBranch(branch);
					}
					
					//Get csc name
					if (properyJSONObject.optString("name").equals("DEPOT")) {
						for (int code_index = 0; code_index < AMIConstants.csc_codes.size(); code_index++) {
							if ((properyJSONObject.optString("value")).equals(AMIConstants.csc_codes.get(code_index))){
								csc = AMIConstants.csc_names.get(code_index);
								break;
							}
						}
						dataModel.setDepot(csc);
					}
					
					//Get consumer account no
					if (properyJSONObject.optString("name").equals("CUSTOMER_REF")) {
						dataModel.setCustomerRef(properyJSONObject.optString("value").trim());
					}
					
					//Get transformer code
					if (properyJSONObject.optString("name").equals("SUBSTATION_ID")) {
						dataModel.setSubstationId(properyJSONObject.optString("value"));
					}
					
					//Get meter type id
					if (properyJSONObject.optString("name").equals("SUB_TYPE_ID")) {
						dataModel.setSubTypeId(properyJSONObject.optString("value"));
					}
					
					//Get node type
					if (properyJSONObject.optString("name").equals("NODE_TYPE")) {
						dataModel.setNodeType(properyJSONObject.optString("value"));
					}
					
					//Get account category
					if (properyJSONObject.optString("name").equals("CATEGORY")) {
						dataModel.setCategory(properyJSONObject.optString("value"));
					}
					
					//Get if account has export
					if (properyJSONObject.optString("name").equals("HAS_EXPORT")) {
						dataModel.setHasEbilling(properyJSONObject.optString("value"));
					}
					
					//Get if account is ebill subscriber
					if (properyJSONObject.optString("name").equals("HAS_E_BILLING")) {
						dataModel.setHasEbilling(properyJSONObject.optString("value"));
					}
					
					//Get IP adress of the meter
					if (properyJSONObject.optString("name").equals("IP_ADDRESS")) {
						dataModel.setIpAdress(properyJSONObject.optString("value"));
					}
					
					//Get pole id of the meter
					if (properyJSONObject.optString("name").equals("POLE_ID")) {
						dataModel.setPoleId(properyJSONObject.optString("value"));
					}
					
					//Get imei of the meter
					if (properyJSONObject.optString("name").equals("COM_MODULE_IMEI")) {
						otherInfoJSONObject.put("imei", properyJSONObject.optString("value"));
					}
				}
				
				dataModel.setReqData(otherInfoJSONObject);
				meterInventory.add(dataModel); 
            }   
		}else {
			LOG.error("Error downloading meter inventory with http status code {}",response.code());
		}
		response.close();
		return meterInventory;
	}
	
	
	//Get meter status before the current status for Assigned Meters
	public MeterStatusUpdateDataModel getDetailedMeterStatusInfo(String meterSerial) throws IOException  {
		
		LOG.info("Getting meter status change info for {}",meterSerial);

		MeterStatusUpdateDataModel reqData = new MeterStatusUpdateDataModel();
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/device-mgt/v1.0/devices/power-meter/"+meterSerial+"/status-history";
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONArray responseJSONArray = new JSONArray(jsonString); 
			
			//Since the latest meterStatus is assigned, we need the meterStatus before that
			if (responseJSONArray.length() >= 2) {
				
				JSONObject prevStatusData = responseJSONArray.getJSONObject(responseJSONArray.length()-2);
				
				JSONObject statusData = responseJSONArray.getJSONObject(responseJSONArray.length()-1);
				
				reqData.setSerial(meterSerial);
				reqData.setPrevMeterStatus(prevStatusData.optString("status"));
				
				ZonedDateTime zonedDateTime;
				//Parsing the date - try catch when date has 2 numbers
				try {
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E, dd MMM yyyy HH:mm:ss Z");
					zonedDateTime = ZonedDateTime.parse(statusData.optString("updateTime"), formatter);
				}catch (Exception e) {
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E, d MMM yyyy HH:mm:ss Z");
					zonedDateTime = ZonedDateTime.parse(statusData.optString("updateTime"), formatter);
				}
		        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		        String formattedOutput = zonedDateTime.format(outputFormatter);
		        
				reqData.setUpdatedTime(formattedOutput);
				reqData.setCurrentTime(getTodayDate());
	        }

		}else {
			LOG.error("Error downloading meter status for {} with http status code {}",meterSerial,response.code());
		}
		response.close();
		
		return reqData;
	}
	
	
	
	//Fetch communication module inventory
	public List<AmiDataModel> comInventoryDownload(int offset,int limit) throws IOException  {
		
		List<AmiDataModel> meterInventory = new ArrayList<AmiDataModel>(); 
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/device-mgt/power-meter-dlms/v1.0/devices/com-module?offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit);
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONObject responseJSONObject = new JSONObject(jsonString); 
			
			count = (int) responseJSONObject.optInt("count"); 
			
			JSONArray devicesJSONArray= responseJSONObject.optJSONArray("devices");  
			
			for (int i=0;i<devicesJSONArray.length();i++){  
				
				JSONObject dataJSONObject = devicesJSONArray.optJSONObject(i);
				AmiDataModel dataModel = new AmiDataModel();
				
				JSONArray propertyJSONArray= dataJSONObject.optJSONArray("properties");  
				
				String branch="";
				
				//Get imei no
				dataModel.setSerial(dataJSONObject.optString("deviceIdentifier"));
				
				//Get module current status
				dataModel.setStatus(dataJSONObject.optJSONObject("enrolmentInfo").optString("status"));
				
				for (int j=0;j<propertyJSONArray.length();j++){ 
					
					JSONObject properyJSONObject = propertyJSONArray.getJSONObject(j);
					
					//Get branch name
					if (properyJSONObject.optString("name").equals("BRANCH")) {
						for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
							if ((properyJSONObject.optString("value")).equals(AMIConstants.branch_codes.get(code_index))){
								branch = AMIConstants.branch_names.get(code_index);
								break;
							}
						}
						dataModel.setBranch(branch);
					}
					
					//Get sub type id
					if (properyJSONObject.optString("name").equals("SUB_TYPE_ID")) {
						dataModel.setSubTypeId(properyJSONObject.optString("value"));
					}
				}
				meterInventory.add(dataModel); 
            }   
			
		}else {
			LOG.error("Error downloading meter inventory with http status code {}",response.code());
		}
		
		response.close();
		return meterInventory;
	}
	
	
	
	
	//Get meter allocation requests
	public List<AmiDataModel> getMeterAllocationRequests(int offset,int limit) throws IOException  {
		
		List<AmiDataModel> meterRequestsArray = new ArrayList<AmiDataModel>(); 
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/meter-request/v1.0/meter-allocation/view?offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit);
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONObject responseJSONObject = new JSONObject(jsonString); 
			
			count = (int) responseJSONObject.optInt("count"); 
			
			JSONArray requestJSONArray= responseJSONObject.optJSONArray("requests");  
			
			for (int i=0;i<requestJSONArray.length();i++){  
				
				JSONObject dataJSONObject = requestJSONArray.optJSONObject(i);
				AmiDataModel dataModel = new AmiDataModel();
				
				
				dataModel.setSerial(dataJSONObject.optString("requestID"));
				dataModel.setNodeType(dataJSONObject.optString("nodeType"));
				dataModel.setSubTypeId(dataJSONObject.optString("subTypeId"));
				
				//Get branch name
				String branch="";
				for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
					if ((dataJSONObject.optString("branch")).equals(AMIConstants.branch_codes.get(code_index))){
						branch = AMIConstants.branch_names.get(code_index);
						break;
					}
				}
				dataModel.setBranch(branch);
				
				dataModel.setCategory(dataJSONObject.optString("installationType"));
				
				JSONObject reqData = new JSONObject();
				
				//Convert milliseconds to date format
				try {
					String requestDate = Instant.ofEpochMilli ( Long.parseLong ( dataJSONObject.optString("requestedDate") ) ).truncatedTo(ChronoUnit.SECONDS).toString().split("T")[0];
					SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");					
					reqData.put("requestDate", df.format(df.parse(requestDate)));
				} catch (ParseException e) {}
				
				reqData.put("requestRef", dataJSONObject.optString("reference"));
				reqData.put("requestStatus", dataJSONObject.optString("status"));
				reqData.put("requestedCount", dataJSONObject.optString("requestedCount"));
				reqData.put("acceptedCount", dataJSONObject.optString("acceptedCount"));
				reqData.put("requestRemarks", dataJSONObject.optString("remarks"));
				reqData.put("requestPurpose", dataJSONObject.optString("purpose"));
				reqData.put("requestedBy", dataJSONObject.optString("requestedBy"));
				
				
				dataModel.setReqData(reqData);
				meterRequestsArray.add(dataModel); 
            }   
			
		}else {
			LOG.error("Error downloading meter allocation requests with http status code {}",response.code());
		}
		
		response.close();
		return meterRequestsArray;
	}
	
	
	
	//Get individual request information
	public DetailedMeterReqModel getDetailedMeterAllocationRequestInfo(String requestId) throws IOException  {
		
		LOG.info("Getting the details for request id {}",requestId);
		
		DetailedMeterReqModel responseModel = new DetailedMeterReqModel();
		List<String> assignedMeters = new ArrayList<>();
		
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/meter-request/v1.0/meter-allocation/view/"+requestId;
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONObject responseJSONObject = new JSONObject(jsonString); 
			
			JSONArray metersJSONArray = responseJSONObject.optJSONArray("meterAssignments");
			for (int i=0;i<metersJSONArray.length();i++){  
				JSONObject meterJSONObject = metersJSONArray.getJSONObject(i);
				assignedMeters.add(meterJSONObject.optString("deviceIdentifier"));
			}
			responseModel.setMeterSerials(assignedMeters);
			responseModel.setDispatchedDate(null);
			
			//Check if the meter has been dispatched
			JSONArray processJSONArray = responseJSONObject.optJSONArray("requestLifecycleEvents");
			for (int j=0;j<processJSONArray.length();j++){  
				JSONObject actionJSONObject = processJSONArray.getJSONObject(j);
				if (actionJSONObject.optString("status").equals("DISPATCHED")) {
					
					try {
						String requestDate = Instant.ofEpochMilli ( Long.parseLong ( actionJSONObject.optString("updatedDate")) ).truncatedTo(ChronoUnit.SECONDS).toString().split("T")[0];
						SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");	
						responseModel.setDispatchedDate(df.format(df.parse(requestDate)));
					} catch (ParseException e) {}
					break;
				}
			}
			
		}else {
			LOG.error("Error downloading meter allocation details for {} with http status code {}",requestId,response.code());
		}
		
		response.close();
		return responseModel;
	}
	
	
	
	
	//Get communication module allocation requests
	public List<AmiDataModel> getComAllocationRequests(int offset,int limit) throws IOException  {
		
		List<AmiDataModel> meterRequestsArray = new ArrayList<AmiDataModel>(); 
		String accessToken =httpClient.getNewAccessToken();
		
		String accessUrl=AMIConstants.amiURL+"/api/meter-request/v1.0/com-allocation/view?offset="+String.valueOf(offset)+"&limit="+String.valueOf(limit);
		
		Request request = new Request.Builder().url(accessUrl).get()
				.addHeader("Authorization", "Bearer " + accessToken)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		
		Response response = httpClient.getClient().newCall(request).execute();
		
		if (response.code()==200) {
			
			String jsonString = response.body().string();
			JSONObject responseJSONObject = new JSONObject(jsonString); 
			
			count = (int) responseJSONObject.optInt("count"); 
			
			JSONArray requestJSONArray= responseJSONObject.optJSONArray("requests");  
			
			for (int i=0;i<requestJSONArray.length();i++){  
				
				JSONObject dataJSONObject = requestJSONArray.optJSONObject(i);
				AmiDataModel dataModel = new AmiDataModel();
				
				
				dataModel.setSerial(dataJSONObject.optString("requestID"));
				dataModel.setSubTypeId(dataJSONObject.optString("moduleType"));
				
				//Get branch name
				String branch="";
				for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
					if ((dataJSONObject.optString("branch")).equals(AMIConstants.branch_codes.get(code_index))){
						branch = AMIConstants.branch_names.get(code_index);
						break;
					}
				}
				dataModel.setBranch(branch);
				
				JSONObject reqData = new JSONObject();
				
				//Convert milliseconds to date format
				try {
					String requestDate = Instant.ofEpochMilli ( Long.parseLong ( dataJSONObject.optString("requestedDate") ) ).truncatedTo(ChronoUnit.SECONDS).toString().split("T")[0];
					SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");					
					reqData.put("requestDate", df.parse(requestDate).toString());
				} catch (ParseException e) {
					
				}
				
				reqData.put("requestRef", dataJSONObject.optString("reference"));
				reqData.put("requestStatus", dataJSONObject.optString("status"));
				reqData.put("requestedCount", dataJSONObject.optString("requestedCount"));
				reqData.put("acceptedCount", dataJSONObject.optString("acceptedCount"));
				reqData.put("requestRemarks", dataJSONObject.optString("remarks"));
				reqData.put("requestedBy", dataJSONObject.optString("requestedBy"));
				
				
				dataModel.setReqData(reqData);
				meterRequestsArray.add(dataModel); 
            }   
			
		}else {
			LOG.error("Error downloading meter allocation requests with http status code {}",response.code());
		}
		
		response.close();
		return meterRequestsArray;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}