package com.leco.sdmc.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import com.google.common.collect.ImmutableMap;
import com.leco.sdmc.QueueModel.MeterDataQueueModel;
import com.leco.sdmc.QueueModel.MeterStatusQueueModel;
import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.model.DetailedMeterReqModel;
import com.leco.sdmc.model.HistoricalReadingsEnums;
import com.leco.sdmc.model.LPDataModel;
import com.leco.sdmc.model.MeterReqIdUpdateModel;
import com.leco.sdmc.model.MeterStatusUpdateDataModel;
import com.leco.sdmc.model.NmdLPDataModel;
import com.leco.sdmc.model.ReadingProfileTypeEnums;
import com.leco.sdmc.model.TransactionEnums;
import com.leco.sdmc.util.AMIConstants;

@Service
@Component
public class MainService {
	
	private static final Logger LOG = LoggerFactory.getLogger(MainService.class);

	private final DbService dbService;
	private final AmiService amiService;
	private final OracleQueryService oracleService;
	

	@Autowired
	public MainService(DbService dbService,
			AmiService amiService,
			OracleQueryService oracleService) {
		this.dbService = dbService;
		this.amiService = amiService;
		this.oracleService = oracleService;
	}
	
	//Get today datetime
	private String nowDateTime() {
		String currentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(Calendar.getInstance().getTime());
        return currentDateTime;
	}
	
	
	//Get yesterday date
	private String getYesterdayDateString() {
		final Calendar cal = Calendar.getInstance();
	    cal.add(Calendar.DATE, -1);
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(cal.getTime());
	}

	//Get table name when previous day's data is fetched
	private String getTableName() {
		final Calendar cal = Calendar.getInstance();
	    cal.add(Calendar.DATE, -1);
	    
		int current_month=cal.get(Calendar.MONTH)+1;
		int current_year=cal.get(Calendar.YEAR);
		
		//when month<October, month will have one digit (1 for January)
		final String empty = "";
		String proper_current_month = (current_month < 10 ? "0" : empty) + current_month;
		
		String table=String.valueOf(current_year)+proper_current_month;		
		return table;
	}
	
	
	
	
	
	//Function to sync profile data
	public void downloadReadingProfiles(ReadingProfileTypeEnums profileType) {
		
		MeterDataQueueModel profileModel = new MeterDataQueueModel();
		
		int offset=0;
		int limit=1000;
		int count=0;
		
		String obis = "&obis="+profileType.toString();
		String startTS = null;
		String endTS = null;
		String subTypes="";
		
		
		String previousdayStr=getYesterdayDateString()+" 00:00:00:000";
		LocalDateTime localDateTime1 = LocalDateTime.parse(previousdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
		long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
		
		String currentDayStr=getYesterdayDateString()+" 23:59:59:000";
		LocalDateTime localDateTime2 = LocalDateTime.parse(currentDayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
		long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
		
		
		switch (profileType) {
		case DBE:
			startTS = String.valueOf(instant1);
			endTS = String.valueOf(instant2);
			break;
		case LP:
			startTS = String.valueOf(instant1);
			endTS = String.valueOf(instant2);
			subTypes="&subTypeId=2&subTypeId=5&subTypeId=8";
			break;
		case NLP:
			obis="";
			startTS = String.valueOf(instant1);
			endTS = String.valueOf(instant2);
			subTypes="&subTypeId=7";
			break;
		}
		
		try {
			LOG.info("Started operation for syncing {} profile data",String.valueOf(profileType));
			while(true) {
				
				List<AmiDataModel> downloadedData =amiService.downloadProfileData(offset,limit,startTS,endTS,obis,subTypes);
				
				profileModel.setAmiDataArray(downloadedData);
				profileModel.setTableName(getTableName());
				
				if (count==0) {
					count=amiService.getCount();
					LOG.info("Fetching records from {} to {}",startTS,endTS);
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				
				switch (profileType) {
				case DBE:
					dbService.submitDayBillingDataToDbQueue(profileModel);
					break;
				case LP:
					dbService.submitLPDataToDbQueue(profileModel);
					break;
				case NLP:
					dbService.submitNmdLPDataToDbQueue(profileModel);
					break;
				}
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					
					if (count>0) {
						switch (profileType) {
						case DBE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.DAY_BILLING_SYNC), nowDateTime(), "success");
							break;
						case LP:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.PROFILE_SYNC), nowDateTime(), "success");
							break;
						case NLP:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.NMD_LP_SYNC), nowDateTime(), "success");
							break;
						}
					}else {
						switch (profileType) {
						case DBE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.DAY_BILLING_SYNC), nowDateTime(), "failed");
							break;
						case LP:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.PROFILE_SYNC), nowDateTime(), "failed");
							break;
						case NLP:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.NMD_LP_SYNC), nowDateTime(), "failed");
							break;
						}
					}
					
					
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			
			switch (profileType) {
			case DBE:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.DAY_BILLING_SYNC), nowDateTime(), ex.toString());
				break;
			case LP:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.PROFILE_SYNC), nowDateTime(), ex.toString());
				break;
			case NLP:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.NMD_LP_SYNC), nowDateTime(), ex.toString());
				break;
			}
			LOG.info("Error in operation to sync {} profile data as {}",String.valueOf(profileType),ex.toString());
		}
	}
	
	//Function to sync historical reading data
	public void downloadHistoricalReading(HistoricalReadingsEnums operationCode) {
			
		List<AmiDataModel> meterReadingResponse = new ArrayList<>();
		
		int offset=0;
		int limit=1000;
		int count=0;
		String operationType = operationCode.toString();
			
		String startTS = null;
		String endTS = null;
		
		String onlyFirst = "";
		
		String previousdayStr1=getYesterdayDateString()+" 00:00:01:000";
		LocalDateTime localDateTime1 = LocalDateTime.parse(previousdayStr1,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
		long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
		
		String previousdayStr2=getYesterdayDateString()+" 23:59:59:000";
		LocalDateTime localDateTime2 = LocalDateTime.parse(previousdayStr2,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
		long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();

		
			
		switch (operationCode) {
		
		case BILLING_REGISTERS_RETRIEVE:
			startTS = String.valueOf(instant1);
			endTS = String.valueOf(instant2);
			break;
			
		case STATUS_RETRIEVE:
			startTS = "";
			break;
			
		case ONLYFIRST:
			operationType = HistoricalReadingsEnums.BILLING_REGISTERS_RETRIEVE.toString();
			long currentTS=System.currentTimeMillis();
			endTS=String.valueOf(currentTS);
			
			onlyFirst = "&onlyFirst=true";
			int current_month=Calendar.getInstance().get(Calendar.MONTH)+1;
			int current_year=Calendar.getInstance().get(Calendar.YEAR);
			
			//when month<October, month will have one digit (1 for January)
			final String empty = "";
			String proper_current_month = (current_month < 10 ? "0" : empty) + current_month;
			
			String Current_month=String.valueOf(current_year)+"-"+proper_current_month+"-01";
			String monthfirstStr=Current_month+" 00:01:00:000";
			
			LocalDateTime localDateTime = LocalDateTime.parse(monthfirstStr,
			        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));

			long instant = (localDateTime.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
			
			startTS=String.valueOf(instant);
			break;
		}
			
		
		try {
			LOG.info("Started operation for syncing {} reading data",String.valueOf(operationCode));
			while(true) {
				
				MeterDataQueueModel readingModel = new MeterDataQueueModel();
				
				List<AmiDataModel> downloadedData =amiService.downloadHistoricalReading(offset,limit,startTS,endTS,operationType,onlyFirst);
				
				readingModel.setAmiDataArray(downloadedData);
				
				
				if (count==0) {
					count=amiService.getCount();
					
					LOG.info("Fetching records from {} to {}",startTS,endTS);
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				
				switch (operationCode) {
				case BILLING_REGISTERS_RETRIEVE:
					readingModel.setTableName(getTableName());
					meterReadingResponse.addAll(downloadedData);
					dbService.submitReadingDataToDbQueue(readingModel);
					break;
				case STATUS_RETRIEVE:
					readingModel.setTableName(AMIConstants.currentYearMonth);
					dbService.submitMeterStatusToDbQueue(readingModel);
					break;	
				case ONLYFIRST:
					readingModel.setTableName(AMIConstants.currentYearMonth);
					meterReadingResponse.addAll(downloadedData);
					dbService.submitBillingReadingToDbQueue(readingModel);
					break;
				}
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					
					if (count>0) {
						switch (operationCode) {
						case BILLING_REGISTERS_RETRIEVE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.DAILY_READING_SYNC), nowDateTime(), "success");
							//Add data to oracle db
							oracleService.addDailyReadingsToOracle(meterReadingResponse);
							break;
						case STATUS_RETRIEVE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_STATUS_SYNC), nowDateTime(), "success");
							break;
						case ONLYFIRST:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.ONLY_FIRST_READING_SYNC), nowDateTime(), "success");
							//Add data to oracle db
							oracleService.addBillingReadingsToOracle(meterReadingResponse);
							break;
						}
					}else {
						switch (operationCode) {
						case BILLING_REGISTERS_RETRIEVE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.DAILY_READING_SYNC), nowDateTime(), "No data downloaded");
							break;
						case STATUS_RETRIEVE:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_STATUS_SYNC), nowDateTime(), "No data downloaded");
							break;
						case ONLYFIRST:
							dbService.insertTransactionData(String.valueOf(TransactionEnums.ONLY_FIRST_READING_SYNC), nowDateTime(), "No data downloaded");
							break;
						}
					}
					
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			
			switch (operationCode) {
			
			case BILLING_REGISTERS_RETRIEVE:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.DAILY_READING_SYNC), nowDateTime(), ex.toString());
				break;
			case STATUS_RETRIEVE:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_STATUS_SYNC), nowDateTime(), ex.toString());
				break;
			case ONLYFIRST:
				dbService.insertTransactionData(String.valueOf(TransactionEnums.ONLY_FIRST_READING_SYNC), nowDateTime(), ex.toString());
				break;
			}
			LOG.info("Error in operation to sync {} reading data as {}",String.valueOf(operationCode),ex.toString());
		}
		return;
	}

	
	
	//Names of the tables with AMI data dumps
	public Map<String, String> tableNames = ImmutableMap.<String, String>builder()
			.put("dump.PROFILE_READINGS_2025_6","202506")
		    .build();
					
	
	
	//Sync data from AMI reading dumps
	public void syncFromDump() {
		
		for (String tableName : tableNames.keySet()) {
			
			int offset=0;
			int limit=10000;
			
			try {
				LOG.info("Started Fetching records from db dump table {} ",tableName);
				while(true) {
					
					LOG.info("Fetching records from {} to {}",offset,offset+limit);
					List<AmiDataModel> mainDataArray = dbService.fetchLPDumpData(tableName,limit, offset);
					
					if (mainDataArray.size()>0){
												
						MeterDataQueueModel lpDumpModel = new MeterDataQueueModel();
						lpDumpModel.setAmiDataArray(mainDataArray);
						lpDumpModel.setTableName(tableNames.get(tableName));
						
						dbService.insertLpDumpData(lpDumpModel);
						offset=offset+limit;

					}else {
						LOG.info("Finished Fetching records from table {} ",tableName);
						break;	
					}
					
					TimeUnit.SECONDS.sleep(5);
				}
			}catch (Exception ex) {
				LOG.info("Error in fetching records from table {} as {}",tableName,ex.toString());
			}
			
		}
	}
	
	
	//Sync form NMD dump
	public void syncFromNmdDump() {
		String tableName = "dumpDb.PROFILE_READINGS_2025_7";
		int offset=0;
		int limit=10000;
		
		try {
			LOG.info("Started Fetching records from db dump table {} ",tableName);
			while(true) {
				
				LOG.info("Fetching records of table {} from {} to {}",tableName,offset,offset+limit);
				List<AmiDataModel> mainDataArray = dbService.fetchNmdLPDumpData(tableName, limit, offset);
				
				if (mainDataArray.size()>0){
					
					MeterDataQueueModel lpDumpModel = new MeterDataQueueModel();
					lpDumpModel.setAmiDataArray(mainDataArray);
					lpDumpModel.setTableName("202507");
					
					dbService.submitNmdLpDumpDataToDbQueue(lpDumpModel);
					offset=offset+limit;

				}else {
					LOG.info("Finished Fetching records from table {} ",tableName);
					break;	
				}
				
				TimeUnit.SECONDS.sleep(6);
			}
		}catch (Exception ex) {
			LOG.info("Error in fetching records from table {} as {}",tableName,ex.toString());
		}
	}
	
	//Sync from same db for LP data
	public void syncFromSameLPData() {
		
		int offset=0;
		int limit=10000;
		
		try {
			LOG.info("Started Fetching records from table 202509");
			while(true) {
				
				LOG.info("Fetching records of table 202510 from {} to {}",offset,offset+limit);
				List<LPDataModel> mainDataArray = dbService.fetchSameLPData("load_profile.202510", limit, offset);
				
				if (mainDataArray.size()>0){		
					dbService.submitSameLPDataToDbQueue(mainDataArray);
					offset=offset+limit;

				}else {
					LOG.info("Finished Fetching records from table 202510");
					break;	
				}
				
				TimeUnit.SECONDS.sleep(5);
			}
		}catch (Exception ex) {
			LOG.info("Error in fetching records from table 202510 as {}",ex.toString());
		}
	}
	
	
	public void syncFromSameNmdLPData() {
		
		int offset=0;
		int limit=10000;
		
		try {
			LOG.info("Started Fetching records from db dump table 202507");
			while(true) {
				
				LOG.info("Fetching records of table 202508 from {} to {}",offset,offset+limit);
				List<NmdLPDataModel> mainDataArray = dbService.fetchSameNmdLPData("nmd_profile.202508_1", limit, offset);
				
				if (mainDataArray.size()>0){		
					dbService.submitSameNmdLPDataToDbQueue(mainDataArray);
					offset=offset+limit;

				}else {
					LOG.info("Finished Fetching records from table 202507");
					break;	
				}
				
				TimeUnit.SECONDS.sleep(5);
			}
		}catch (Exception ex) {
			LOG.info("Error in fetching records from table 202507 as {}",ex.toString());
		}
	}
	
	

	//Download meter inventory data
	public List<AmiDataModel> downloadMeterInventory() {
		
		List<AmiDataModel> meterIventoryResponse = new ArrayList<>();
		
		int offset=0;
		int limit=1000;
		int count=0;
			
		try {
			LOG.info("Started operation for syncing meter inventory data");
			while(true) {
				List<AmiDataModel> downloadedData =amiService.meterInventoryDownload(offset, limit);
				
				if (count==0) {
					count=amiService.getCount();
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				dbService.submitMeterInventoryDataToDbQueue(downloadedData);
				
				
				meterIventoryResponse.addAll(downloadedData);
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					
					if (count>0) {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_INVENTORY_SYNC), nowDateTime(), "success");
					}else {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_INVENTORY_SYNC), nowDateTime(), "failed");
					}
					
					TimeUnit.SECONDS.sleep(10);
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_INVENTORY_SYNC), nowDateTime(), ex.toString());
			LOG.error("Error in meter inventory sync operation as {}",ex.toString());
		}
		return meterIventoryResponse;
	}
	
	
	//Download communication mdoule inventory data
	public void downloadComInventory() {
				
		int offset=0;
		int limit=1000;
		int count=0;
			
		try {
			LOG.info("Started operation for syncing com inventory data");
			while(true) {
				List<AmiDataModel> downloadedData =amiService.comInventoryDownload(offset, limit);
				
				if (count==0) {
					count=amiService.getCount();
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				dbService.submitComInvenoryDataToDbQueue(downloadedData);
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					dbService.insertTransactionData(String.valueOf(TransactionEnums.COM_INVENTORY_SYNC), nowDateTime(), "success");
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			dbService.insertTransactionData(String.valueOf(TransactionEnums.COM_INVENTORY_SYNC), nowDateTime(), ex.toString());
			LOG.error("Error in com inventory sync operation as {}",ex.toString());
		}
	}

	
	//Download Meter inventory requests
	public List<AmiDataModel> downloadMeterRequests() {
		
		List<AmiDataModel> responseData = new ArrayList<>();
		int offset=0;
		int limit=1000;
		int count=0;
			
		try {
			LOG.info("Started operation for syncing meter allocation requests data");
			while(true) {
				List<AmiDataModel> downloadedData =amiService.getMeterAllocationRequests(offset, limit);
				
				if (count==0) {
					count=amiService.getCount();
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				dbService.submitMeterRequestsToDbQueue(downloadedData);
				responseData.addAll(downloadedData);
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					if (count>0) {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_REQUEST_SYNC), nowDateTime(), "success");
					}else {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_REQUEST_SYNC), nowDateTime(), "failed");
					}
					
					TimeUnit.SECONDS.sleep(15);
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			dbService.insertTransactionData(String.valueOf(TransactionEnums.METER_REQUEST_SYNC), nowDateTime(), ex.toString());
			LOG.error("Error in meter allocation requests sync operation as {}",ex.toString());
		}
		return responseData;
	}
	
	
	
	//Download com alocation requests data
	public void downloadComRequests() {
		
		int offset=0;
		int limit=1000;
		int count=0;
			
		try {
			LOG.info("Started operation for syncing com allocation requests data");
			while(true) {
				List<AmiDataModel> downloadedData =amiService.getComAllocationRequests(offset, limit);
				
				if (count==0) {
					count=amiService.getCount();
					LOG.info("Records count {}",count);
		        }
				
				offset=offset+limit;
				dbService.submitComRequestsToDbQueue(downloadedData);
				
				if (offset>count){
					LOG.info("Fetched {} records",count);
					if (count>0) {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.COM_REQUEST_SYNC), nowDateTime(), "success");
					}else {
						dbService.insertTransactionData(String.valueOf(TransactionEnums.COM_REQUEST_SYNC), nowDateTime(), "failed");
					}
					
					break;
				}
				LOG.info("Fetched {} records and remaining is {}",limit,(count-offset));	
				TimeUnit.SECONDS.sleep(10);
		    }
			
		}catch (Exception ex) {
			dbService.insertTransactionData(String.valueOf(TransactionEnums.COM_REQUEST_SYNC), nowDateTime(), ex.toString());
			LOG.error("Error in com allocation requests sync operation as {}",ex.toString());
		}
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	//Function to create SDMC evaluation report
	public void createEvalReport()  {
		
		List<AmiDataModel> assignedMeterInventory = new ArrayList<>();
		List<String> meterStatusArray = Arrays.asList("ASSIGNED","READY_TO_CONNECT");
		
		//Get the total meter data
		List<AmiDataModel> meterInventory = downloadMeterInventory();
		
		//Filter out assigned meter data
		for (int i=0;i<meterInventory.size();i++){  
			AmiDataModel meterModel = meterInventory.get(i);
			if (meterStatusArray.contains(meterModel.getStatus())) {
				assignedMeterInventory.add(meterModel);
			}
		}
		
		MeterDataQueueModel assignedMeterInventoryModel = new MeterDataQueueModel();
		assignedMeterInventoryModel.setAmiDataArray(assignedMeterInventory);
		assignedMeterInventoryModel.setTableName(AMIConstants.currentYearMonth);
		
		dbService.submitAssignedMeterInventoryDataToDbQueue(assignedMeterInventoryModel);
		
		//Get status history of the meters
		List<MeterStatusUpdateDataModel> meterStatusChangeArray = new ArrayList<>();
		for (int i=0;i<assignedMeterInventory.size();i++){  
			AmiDataModel dataModel = assignedMeterInventory.get(i);
			
			//Filter out other types of states
			if (meterStatusArray.contains(dataModel.getStatus())) {
				
				String meterSerial = dataModel.getSerial();
				
				try {
					MeterStatusUpdateDataModel meterReqData = amiService.getDetailedMeterStatusInfo(meterSerial);
					meterStatusChangeArray.add(meterReqData);
				}catch (Exception ex) {
					LOG.error("Error in getting meter status history for {} as {}",meterSerial,ex.toString());
				}
			}
		}
		
		//Update the database with the status history details
		MeterStatusQueueModel assignedMeterStatusDataModel = new MeterStatusQueueModel();
		assignedMeterStatusDataModel.setAmiDataArray(meterStatusChangeArray);
		assignedMeterStatusDataModel.setTableName(AMIConstants.currentYearMonth);
		
		dbService.submitAssignedMeterStatusUpdateToDbQueue(assignedMeterStatusDataModel);
		
		
		//Get individual meter request details
		List<AmiDataModel> meterRequestData = downloadMeterRequests();

		for (int i=0;i<meterRequestData.size();i++){  
			
			AmiDataModel dataModel = meterRequestData.get(i);
			String reqId = dataModel.getSerial();
			
			if (dbService.getMeterRequestStatus(reqId).equals("FALSE")) {
				
				try {
					DetailedMeterReqModel detailedModel = amiService.getDetailedMeterAllocationRequestInfo(reqId);
					List<String> meterSerialArray = detailedModel.getMeterSerials();
					String dispatchedDate = detailedModel.getDispatchedDate();
					
					//Check if the meters have been dispatched
					if (dispatchedDate!=null) {
						
						List<MeterReqIdUpdateModel> meterReqIdUpdateArray = new ArrayList<>();
						
						for (int j=0;j<meterSerialArray.size();j++){  
							MeterReqIdUpdateModel meterReqModel = new MeterReqIdUpdateModel();
							meterReqModel.setMeterReqId(reqId);
							meterReqModel.setSerial(meterSerialArray.get(j));
							meterReqIdUpdateArray.add(meterReqModel);
						}
						//Update db
						dbService.submitMeterReqIdUpdateToDbQueue(meterReqIdUpdateArray);
						dbService.updateMeterRequestStatus(reqId,dispatchedDate);
					}
					
					
					//If the meter request is either cancelled or rejected, mark request status true.
					if (AMIConstants.inactive_meter_request_states.contains(dataModel.getStatus())) {
						dbService.updateMeterRequestStatus(reqId,dataModel.getReqData().optString("requestDate"));
					}
					
				}catch (Exception ex) {
					LOG.error("Error in getting meter request details for id {} as {}",reqId,ex.toString());
				}
			}
		}
		
		//Download com inventory
		downloadComInventory();
		
		//Add cooling time before com inventory sync
		try {
			TimeUnit.SECONDS.sleep(10);
		} catch (Exception e) {}
		
		//Download com requests
		downloadComRequests();
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
		
		
		
		
		
		
		
		
		
		
		
		
		