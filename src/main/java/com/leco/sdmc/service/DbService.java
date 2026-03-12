package com.leco.sdmc.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.leco.sdmc.DayBillingModel.DailyBillingResponseDto;
import com.leco.sdmc.DayBillingModel.DayBillingDataDto;
import com.leco.sdmc.DayBillingModel.DayBillingReadingsDto;
import com.leco.sdmc.DayBillingModel.DbDataDto;
import com.leco.sdmc.DayBillingModel.MeterInfoDto;
import com.leco.sdmc.DayBillingModel.OracleAccountDataModel;
import com.leco.sdmc.QueueModel.MeterDataQueueModel;
import com.leco.sdmc.QueueModel.MeterStatusQueueModel;
import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.model.LPDataModel;
import com.leco.sdmc.model.MeterReqIdUpdateModel;
import com.leco.sdmc.model.NmdLPDataModel;
import com.leco.sdmc.repository.JdbcRepository;
import com.leco.sdmc.util.AMIConstants;
import com.leco.sdmc.util.OtherUtils;

@Service
@Component
@EnableScheduling
public class DbService implements DbExecutionService{
	
	static final Logger LOG = LoggerFactory.getLogger(DbService.class);
	
	
	@Autowired
	JdbcRepository jdbcRespository;
	
	
	private final OracleQueryService oracleService;
	private final AmiService amiService;
	
	
	//DB queues
	private BlockingQueue<MeterDataQueueModel> dayBillingReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> lpDumpReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> nmdLpDumpReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> profileDataReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> nmdProfileDataReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> readingDataReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> billngDataReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> statusDataReqBlockingQueue;
	private BlockingQueue<List<AmiDataModel>> meterInventoryReqBlockingQueue;
	private BlockingQueue<MeterDataQueueModel> assignedMeterReqBlockingQueue;
	private BlockingQueue<List<AmiDataModel>> comInventoryReqBlockingQueue;
	private BlockingQueue<List<AmiDataModel>> meterAllocationDataReqBlockingQueue;
	private BlockingQueue<List<AmiDataModel>> comAllocationDataReqBlockingQueue;
	private BlockingQueue<MeterStatusQueueModel> meterStatusUpdateReqBlockingQueue;
	private BlockingQueue<List<MeterReqIdUpdateModel>> meterReqIdUpdateReqBlockingQueue;
	
	
	private BlockingQueue<List<LPDataModel>> sameLPdataReqBlockingQueue;
	private BlockingQueue<List<NmdLPDataModel>> sameNmdLPdataReqBlockingQueue;
	
	//Set queue sizes
	@Autowired
	public DbService(AmiService amiService,
			OracleQueryService oracleService) {
		this.amiService = amiService;
		this.oracleService = oracleService;
		
		dayBillingReqBlockingQueue = new LinkedBlockingDeque<>(10000000);
		lpDumpReqBlockingQueue = new LinkedBlockingDeque<>(10000000);
		nmdLpDumpReqBlockingQueue = new LinkedBlockingDeque<>(10000000);
		profileDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		nmdProfileDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		readingDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		billngDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		statusDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		meterInventoryReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		assignedMeterReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		comInventoryReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		meterAllocationDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		comAllocationDataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		meterStatusUpdateReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		meterReqIdUpdateReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		
		sameLPdataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		sameNmdLPdataReqBlockingQueue = new LinkedBlockingDeque<>(1000000);
		
		initiateThread();
	}
	
	//Inititate new thread for DB inserts
	private void initiateThread() {
		Thread thread = new Thread(() -> {
			
			while (true) {
				
				//Check day billing data request queue
				if (!dayBillingReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel profileData = dayBillingReqBlockingQueue.poll();
					insertDailyBillingData(profileData);
				}
				//Check load profile dump data request queue
				if (!lpDumpReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel lpDumpData = lpDumpReqBlockingQueue.poll();
					insertLpDumpData(lpDumpData);
				}
				//Check load profile dump data request queue
				if (!nmdLpDumpReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel lpDumpData = nmdLpDumpReqBlockingQueue.poll();
					insertNmdLpDumpData(lpDumpData);
				}
				//Check profile data request queue
				if (!profileDataReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel profileData = profileDataReqBlockingQueue.poll();
					insertProfileData(profileData);
				}
				//Check nmd profile data request queue
				if (!nmdProfileDataReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel nmdProfileData = nmdProfileDataReqBlockingQueue.poll();
					insertNmdProfileData(nmdProfileData);
				}
				//Check reading data request queue
				if (!readingDataReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel readingData = readingDataReqBlockingQueue.poll();
					insertReadingData(readingData);
				}
				//Check billing reading data request queue
				if (!billngDataReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel billingReadingData = billngDataReqBlockingQueue.poll();
					insertBillingReadingData(billingReadingData);
				}
				//Check status data request queue
				if (!statusDataReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel statusData = statusDataReqBlockingQueue.poll();
					insertMeterStatusData(statusData);
				}
				//Check meter inventory data request queue
				if (!meterInventoryReqBlockingQueue.isEmpty()) {
					List<AmiDataModel> meterInventoryData = meterInventoryReqBlockingQueue.poll();
					insertMeterInventoryData(meterInventoryData);
				}
				//Check assigned meter inventory data request queue
				if (!assignedMeterReqBlockingQueue.isEmpty()) {
					MeterDataQueueModel assignedMeterInventoryData = assignedMeterReqBlockingQueue.poll();
					insertAssignedMeterInventoryData(assignedMeterInventoryData);
				}
				//Check com inventory data request queue
				if (!comInventoryReqBlockingQueue.isEmpty()) {
					List<AmiDataModel> comInventoryData = comInventoryReqBlockingQueue.poll();
					insertComInventoryData(comInventoryData);
				}
				//Check meter allocation request data request queue
				if (!meterAllocationDataReqBlockingQueue.isEmpty()) {
					List<AmiDataModel> meterAllocationReqData = meterAllocationDataReqBlockingQueue.poll();
					insertMeterAllocationData(meterAllocationReqData);
				}
				//Check com allocation request data request queue
				if (!comAllocationDataReqBlockingQueue.isEmpty()) {
					List<AmiDataModel> comAllocationReqData = comAllocationDataReqBlockingQueue.poll();
					insertComAllocationData(comAllocationReqData);
				}
				//Check meter status update request queue
				if (!meterStatusUpdateReqBlockingQueue.isEmpty()) {
					MeterStatusQueueModel meterStatusUpdateReqData = meterStatusUpdateReqBlockingQueue.poll();
					insertMeterStatusUpdateData(meterStatusUpdateReqData);
				}
				//Check meter request id update request queue
				if (!meterReqIdUpdateReqBlockingQueue.isEmpty()) {
					List<MeterReqIdUpdateModel> meterReqIdUpdateReqData = meterReqIdUpdateReqBlockingQueue.poll();
					insertMeterReqIdUpdateData(meterReqIdUpdateReqData);
				}
				
				//Check data for same LP data
				if (!sameLPdataReqBlockingQueue.isEmpty()) {
					List<LPDataModel>sameLPData = sameLPdataReqBlockingQueue.poll();
					insertSameLPData(sameLPData);
				}
				
				//Check data for same Nmd LP data
				if (!sameNmdLPdataReqBlockingQueue.isEmpty()) {
					List<NmdLPDataModel>sameLPData = sameNmdLPdataReqBlockingQueue.poll();
					insertSameNmdLPData(sameLPData);
				}
			}
		});
		thread.setName("DB_THREAD");
		thread.start();
		LOG.info("Worker Thread {} initiated successfully",thread.getName());
	}
	
	@Override
	public void submitDayBillingDataToDbQueue(MeterDataQueueModel dayBillingModel) {
		dayBillingReqBlockingQueue.add(dayBillingModel);	
	}
	
	@Override
	public void submitLpDumpDataToDbQueue(MeterDataQueueModel lpDumpModel) {
		lpDumpReqBlockingQueue.add(lpDumpModel);
	}
	
	@Override
	public void submitNmdLpDumpDataToDbQueue(MeterDataQueueModel nmdLpDumpModel) {
		nmdLpDumpReqBlockingQueue.add(nmdLpDumpModel);
		
	}
	
	@Override
	public void submitNmdLPDataToDbQueue(MeterDataQueueModel nmdProfileDataModel) {
		nmdProfileDataReqBlockingQueue.add(nmdProfileDataModel);
		
	}

	@Override
	public void submitLPDataToDbQueue(MeterDataQueueModel profileDataModel) {
		profileDataReqBlockingQueue.add(profileDataModel);
		
	}

	@Override
	public void submitReadingDataToDbQueue(MeterDataQueueModel meterReadingModel) {
		readingDataReqBlockingQueue.add(meterReadingModel);
		
	}

	@Override
	public void submitBillingReadingToDbQueue(MeterDataQueueModel billingReadingModel) {
		billngDataReqBlockingQueue.add(billingReadingModel);
		
	}
	
	@Override
	public void submitMeterStatusToDbQueue(MeterDataQueueModel statusRetrievalModel) {
		statusDataReqBlockingQueue.add(statusRetrievalModel);
		
	}

	@Override
	public void submitMeterInventoryDataToDbQueue(List<AmiDataModel> meterInventoryModel) {
		meterInventoryReqBlockingQueue.add(meterInventoryModel);
		
	}

	@Override
	public void submitAssignedMeterInventoryDataToDbQueue(MeterDataQueueModel assignedMeterInventoryModel) {
		assignedMeterReqBlockingQueue.add(assignedMeterInventoryModel);
		
	}
	
	@Override
	public void submitComInvenoryDataToDbQueue(List<AmiDataModel> comInventoryModel) {
		comInventoryReqBlockingQueue.add(comInventoryModel);
		
	}

	@Override
	public void submitMeterRequestsToDbQueue(List<AmiDataModel> meterAllocationDataModel) {
		meterAllocationDataReqBlockingQueue.add(meterAllocationDataModel);
		
	}
	
	@Override
	public void submitComRequestsToDbQueue(List<AmiDataModel> comAllocationDataModel) {
		comAllocationDataReqBlockingQueue.add(comAllocationDataModel);
		
	}

	@Override
	public void submitAssignedMeterStatusUpdateToDbQueue(MeterStatusQueueModel assignedMeterStatusDataModel) {
		meterStatusUpdateReqBlockingQueue.add(assignedMeterStatusDataModel);
		
	}

	@Override
	public void submitMeterReqIdUpdateToDbQueue(List<MeterReqIdUpdateModel> meterReqIdDataModel) {
		meterReqIdUpdateReqBlockingQueue.add(meterReqIdDataModel);
		
	}
	
	
	@Override
	public void submitSameLPDataToDbQueue(List<LPDataModel> sameLPDataModel) {
		sameLPdataReqBlockingQueue.add(sameLPDataModel);
		
	}
	
	@Override
	public void submitSameNmdLPDataToDbQueue(List<NmdLPDataModel> sameLPDataModel) {
		sameNmdLPdataReqBlockingQueue.add(sameLPDataModel);
		
	}
	
	//Create table at startup
	@Scheduled(cron = "1 0 0 1 * *")
	@EventListener(ContextRefreshedEvent.class)
	public void StartApp() {
		ExecutorService SingleThreadEx = Executors.newSingleThreadExecutor();
		SingleThreadEx.submit(() -> createDbTables());  
		SingleThreadEx.shutdown();
	}
	
	//Function to create tables
	public void createDbTables() {
		//Dbs
		jdbcRespository.createMeterDb_Query();
		jdbcRespository.createLoadProfileDb_Query();
		jdbcRespository.createMeterReadingDb_Query();
		jdbcRespository.createMeterStatusDb_Query();
		jdbcRespository.createNmdProfileDb_Query();
		jdbcRespository.createRequestDb_Query();
		jdbcRespository.createAssignedMeterDb_Query();
		jdbcRespository.createBillingReadingDb_Query();
		jdbcRespository.createDayBillingDb_Query();
		//Tables
		jdbcRespository.createCronTable_Query();
		jdbcRespository.insertInitialCronData();
		jdbcRespository.createMeterInventoryTable_Query();
		jdbcRespository.createComInventoryTable_Query();
		jdbcRespository.createMeterInventoryTable_Query();
		jdbcRespository.createMeterRequestTable_Query();
		jdbcRespository.createComRequestTable_Query();
		jdbcRespository.createTransactionsTable_Query();
		jdbcRespository.createDayBillingTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createHistoricalMeterStatusTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createHistoricalReadingTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createBilingReadingTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createLoadProfileTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createNmdLoadProfileTable_Query(AMIConstants.currentYearMonth);
		jdbcRespository.createAssignedMeterInventoryTable_Query(AMIConstants.currentYearMonth);
	}
	
	

	//..........................................Table insert functions....................................//
	//Insert Daily Billing profiles to database
	public void insertDailyBillingData(MeterDataQueueModel profileModel) {
		jdbcRespository.insertDayBillingRecords(profileModel.getAmiDataArray(), profileModel.getTableName());
	}
	
	//Insert load profiles from dump files
	public void insertLpDumpData(MeterDataQueueModel dumpModel) {
		jdbcRespository.insertLpDumpData(dumpModel.getAmiDataArray(), dumpModel.getTableName());
	}
	
	//Insert load profiles from dump files
	public void insertNmdLpDumpData(MeterDataQueueModel dumpModel) {
		jdbcRespository.insertNmdProfileRecords(dumpModel.getAmiDataArray(), dumpModel.getTableName());
	}
		
	//Insert load profiles from API
	public void insertProfileData(MeterDataQueueModel profileModel) {
		jdbcRespository.insertLoadProfileRecords(profileModel.getAmiDataArray(), profileModel.getTableName());
	}
	
	//Insert nmd profie records
	public void insertNmdProfileData(MeterDataQueueModel nmdProfileModel) {
		jdbcRespository.insertNmdProfileRecords(nmdProfileModel.getAmiDataArray(), nmdProfileModel.getTableName());
	}

	//Insert meter readings
	public void insertReadingData(MeterDataQueueModel readingModel) {
		jdbcRespository.insertMeterReadingRecords(readingModel.getAmiDataArray(), readingModel.getTableName());
	}
	
	//Insert onlyFirst billing reading data
	public void insertBillingReadingData(MeterDataQueueModel billingReadingModel) {
		jdbcRespository.insertBillingReadingRecords(billingReadingModel.getAmiDataArray(), billingReadingModel.getTableName());
	}

	//Insert meter status data
	public void insertMeterStatusData(MeterDataQueueModel meterStatusModel) {
		jdbcRespository.insertMeterStatusRecords(meterStatusModel.getAmiDataArray(), meterStatusModel.getTableName());
	}

	//Insert meter inventory data
	public void insertMeterInventoryData(List<AmiDataModel> meterInventoryModel) {
		jdbcRespository.insertMeterInventoryRecords(meterInventoryModel);
	}
	
	//Insert assigned meter inventory data
	public void insertAssignedMeterInventoryData(MeterDataQueueModel assignedMeterInventoryModel) {
		jdbcRespository.insertAssignedMeterInventoryRecords(assignedMeterInventoryModel.getAmiDataArray(), assignedMeterInventoryModel.getTableName());
	}

	//Insert com module inventory data
	public void insertComInventoryData(List<AmiDataModel> comInventoryModel) {
		jdbcRespository.insertComInventoryRecords(comInventoryModel);
	}
	
	//Insert meter allocation request data
	public void insertMeterAllocationData(List<AmiDataModel> meterAllocationModel) {
		jdbcRespository.insertMeterAllocationRecords(meterAllocationModel);
	}
	
	//Insert com allocation request data
	public void insertComAllocationData(List<AmiDataModel> comAllocationModel) {
		jdbcRespository.insertComAllocationRecords(comAllocationModel);
	}

	//Update meter previous state for assigned meter list
	public void insertMeterStatusUpdateData(MeterStatusQueueModel meterStatusUpdateModel) {
		jdbcRespository.updateAssignedMeterStatusData(meterStatusUpdateModel.getAmiDataArray(), meterStatusUpdateModel.getTableName());
	}
	
	//Update meter allocation request id for each meter in the inventory
	public void insertMeterReqIdUpdateData(List<MeterReqIdUpdateModel> meterReqIdUpdateModel) {
		jdbcRespository.updateMeterRequestId(meterReqIdUpdateModel);
	}

	//Insert api schedule transaction details
	public void insertTransactionData(String operation, String datetime,String status) {
		jdbcRespository.insertTransactionData(operation, datetime, status);
	}
	
	
	//Update status of the meter allocation request
	public void updateMeterRequestStatus(String reqId,String dispatchedDate) {
		jdbcRespository.updateStatusAllocationRecords(reqId,dispatchedDate);
	}
	
	
	//Insert same LP data
	public void insertSameLPData(List<LPDataModel> profileModel) {
		jdbcRespository.insertSameLpDataSpecial(profileModel);
	}
	
	//Insert same Nmd LP data
	public void insertSameNmdLPData(List<NmdLPDataModel> profileModel) {
		jdbcRespository.insertSameNmdLpData(profileModel);
	}
	
	
	
	
	
	
	//...................................Data fetch function............................................//
	//Fetch DB dump data
	public List<AmiDataModel> fetchLPDumpData(String tableName,int limit, int offset) {
		List<AmiDataModel> mainDataArray =jdbcRespository.fetchLPData(tableName, limit, offset);
		return mainDataArray;
	}
	
	//Fetch Nmd Lp dump data
	public List<AmiDataModel> fetchNmdLPDumpData(String tableName,int limit, int offset) {
		List<AmiDataModel> mainDataArray =jdbcRespository.fetchNmdLPData(tableName, limit, offset);
		return mainDataArray;
	}
	
	//Get the status of the meter allocation request
	public String getMeterRequestStatus(String reqId) {
		return jdbcRespository.getMeterAllocationRequestStatus(reqId);
	}
	
	//Get the cron schedule expressions for given operation
	public String geCronExpressions(String operation) {
		return jdbcRespository.getSavedCronSchedule(operation);
	}
	
	
	//Fetch LP data from same table
	public List<LPDataModel> fetchSameLPData(String tableName,int limit, int offset) {
		List<LPDataModel> LPDataArray =jdbcRespository.fetchSameLPData(tableName, limit, offset);
		return LPDataArray;
	}
	
	//Fetch NMD LP data from same table
	public List<NmdLPDataModel> fetchSameNmdLPData(String tableName,int limit, int offset) {
		List<NmdLPDataModel> LPDataArray =jdbcRespository.fetchSameNmdLPData(tableName, limit, offset);
		return LPDataArray;
	}
	
	
	public List<String> fetchInventoryData(String tableName,int limit, int offset) {
		List<String> LPDataArray =jdbcRespository.fetchInventory(tableName, limit, offset);
		return LPDataArray;
	}
	
	

	//.................................for API in Day Billing (MyLECO app)...............................
	
	
	//Create meter response
	public List<DayBillingReadingsDto> generateRetailMeterResponse(String meterSerial,String category,String startDateTime,String endDateTime) {
		
		String dbDateFormat = "yyyy-MM-dd";

		List<DayBillingReadingsDto> meterReadingsArray = new ArrayList<>();
		
		if (meterSerial.length()>=8) {
			
			try {
				Integer meterId = Integer.valueOf(meterSerial);						
				String correctedMeterSerial = "0000"+String.valueOf(meterId);

				String startMonth = startDateTime.split("-")[1];
				String startYear = startDateTime.split("-")[0];
				
				String endMonth = endDateTime.split("-")[1];
				String endYear = endDateTime.split("-")[0];
				
				//Pupulate the dates hashmap with relavant dates
				HashMap<String,DbDataDto> dailyUsageMap = new HashMap<String,DbDataDto>();
				List<String> datesArray = new ArrayList<>();
				
				SimpleDateFormat df = new SimpleDateFormat(dbDateFormat);
				Date localStartDate = df.parse(startDateTime);
				Date localEndDate = df.parse(endDateTime);
				
				Calendar calendar = new GregorianCalendar();
			    calendar.setTime(localStartDate);

			    while (calendar.getTime().before(localEndDate)){
			        Date result = calendar.getTime();
			        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			        datesArray.add(dateFormat.format(result));
			        calendar.add(Calendar.DATE, 1);
			    }
				
			    List<DbDataDto> mainDataArray =jdbcRespository.fetchDayBillingData(startYear+startMonth, endYear+endMonth, correctedMeterSerial);
				
				for (int i = 0; i < (mainDataArray.size()); i++) { 
					dailyUsageMap.put(mainDataArray.get(i).getDate(), mainDataArray.get(i));
			    }
				
				if (mainDataArray.size()> 0) {
					
					//Addd data from AMI for missing ones
					for (int n = 0; n < (datesArray.size()); n++) {
						
						if (!dailyUsageMap.containsKey(datesArray.get(n))) {
							
							Calendar calendarDate = Calendar.getInstance();
							Date date=new SimpleDateFormat("yyyy-MM-dd").parse(datesArray.get(n));
					        calendarDate.setTime(date);
					        calendarDate.add(Calendar.DATE, +1);
					        
					        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
							String previousdayStr=dateFormat.format(calendarDate.getTime())+" 00:00:00:000";
							String currentdayStr=dateFormat.format(calendarDate.getTime())+" 23:59:59:000";
							
							LocalDateTime localDateTime1 = LocalDateTime.parse(previousdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
							long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
							
							LocalDateTime localDateTime2 = LocalDateTime.parse(currentdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
							long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();

							
							List<AmiDataModel> profileData = amiService.downloadProfileData(0, 2, String.valueOf(instant1), String.valueOf(instant2), "&obis=DBE", "&serial="+correctedMeterSerial);
							
							MeterDataQueueModel profileModel = new MeterDataQueueModel();
							profileModel.setAmiDataArray(profileData);
							
							
					        int current_month=calendarDate.get(Calendar.MONTH)+1;
							int current_year=calendarDate.get(Calendar.YEAR);
							
							//when month<October, month will have one digit (1 for January)
							final String empty = "";
							String proper_current_month = (current_month < 10 ? "0" : empty) + current_month;
							
							String table=String.valueOf(current_year)+proper_current_month;		
							
							profileModel.setTableName(table);

							submitDayBillingDataToDbQueue(profileModel);
							
							for (int j = 0; j < (profileData.size()); j++) {
								DbDataDto mainDataModel = new DbDataDto();
								mainDataModel.setDate(datesArray.get(n));
								mainDataModel.setExportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_2.8.0")));
								mainDataModel.setImportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_1.8.0")));
								dailyUsageMap.put(datesArray.get(n), mainDataModel);
								mainDataArray.add(mainDataModel);
							}
						}
					}
					
					//Calculate estimated energy
					float estImpEnergy=0;
					float estExpEnergy=0;
					int recordCount=0;
					
					for (int i = 0; i < (mainDataArray.size()); i++) {
				        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						String energyDate =LocalDate.parse(mainDataArray.get(i).getDate(),formatter).minusDays(1).toString();  

						if(dailyUsageMap.get(energyDate)!= null) {
							float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
							float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
							
							recordCount+= 1;							
							estImpEnergy+=(mainDataArray.get(i).getImportTotal()-previousImportEnergy);
							estExpEnergy+=(mainDataArray.get(i).getExportTotal()-previousExportEnergy);
						}
					}
					estImpEnergy=estImpEnergy/recordCount;
					estExpEnergy=estExpEnergy/recordCount;
										
					//Get values per each date
					for (int n = 0; n < (datesArray.size()); n++) {
						
						String selectedDay = datesArray.get(n);
						boolean isDataAvailable=false;
						
						DayBillingReadingsDto meterReadingModel = new DayBillingReadingsDto();
						
						meterReadingModel.setCategory(category);
						meterReadingModel.setMeterID("LECO"+meterSerial);						
						meterReadingModel.setReadDate(selectedDay);
						meterReadingModel.setReadTime("12.00PM");
						
						for (int i = 0; i < (mainDataArray.size()); i++) {
							if (selectedDay.equals(mainDataArray.get(i).getDate())) {
								
								isDataAvailable = true;

								List<DayBillingDataDto> billingDataArray =  new ArrayList<DayBillingDataDto>();
								
								String importDiff=round(Double.valueOf(estImpEnergy),1);
								String exportDiff=round(Double.valueOf(estExpEnergy),1);
								boolean isEstimated = true;
								
								DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								String energyDate =LocalDate.parse(mainDataArray.get(i).getDate(),formatter).minusDays(1).toString();  

								if(dailyUsageMap.get(energyDate)!=null) {
									float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
									importDiff = round(Double.valueOf(mainDataArray.get(i).getImportTotal()-previousImportEnergy),1);	
									
									float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
									exportDiff = round(Double.valueOf(mainDataArray.get(i).getExportTotal()-previousExportEnergy),1);	
								
									isEstimated = false;							
								}
								
								//Import readings
								DayBillingDataDto importDataModel = new DayBillingDataDto();
								
								importDataModel.setReading(round(mainDataArray.get(i).getImportTotal(),1));
								importDataModel.setBandmap("1");
								importDataModel.setMeterBandMapSequence("Import");
								importDataModel.setMeterIndex("1.8.0");
								importDataModel.setCategory(category);
								importDataModel.setDayEnergy(importDiff);
								importDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(importDataModel);
								
								//Export readings
								DayBillingDataDto exportDataModel = new DayBillingDataDto();
								
								exportDataModel.setReading(round(mainDataArray.get(i).getExportTotal(),1));
								exportDataModel.setBandmap("2");
								exportDataModel.setMeterBandMapSequence("Export");
								exportDataModel.setMeterIndex("2.8.0");
								exportDataModel.setCategory(category);
								exportDataModel.setDayEnergy(exportDiff);
								exportDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(exportDataModel);
								
								meterReadingModel.setMeterDataDTOs(billingDataArray);
								meterReadingsArray.add(meterReadingModel);
								break;
							}	
						}
						
						//When data is not available estimate the values
						if (!isDataAvailable) {
							
							List<DayBillingDataDto> billingDataArray =  new ArrayList<DayBillingDataDto>();
							
							String importDiff=round(Double.valueOf(estImpEnergy),1);
							String exportDiff=round(Double.valueOf(estExpEnergy),1);
							float estImpReading=0;
							float estExpReading=0;
							boolean isEstimated = true;
							
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
							String energyDate =LocalDate.parse(selectedDay,formatter).minusDays(1).toString();  

							if(dailyUsageMap.get(energyDate)!=null) {
								float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
								float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
								
								estImpReading=previousImportEnergy+estImpEnergy;
								estExpReading=previousExportEnergy+estExpEnergy;							
							}
							
							//Import readings
							DayBillingDataDto importDataModel = new DayBillingDataDto();
							
							importDataModel.setReading(round(estImpReading,1));
							importDataModel.setBandmap("1");
							importDataModel.setMeterBandMapSequence("Import");
							importDataModel.setMeterIndex("1.8.0");
							importDataModel.setCategory(category);
							importDataModel.setDayEnergy(importDiff);
							importDataModel.setEstimated(isEstimated);
							
							billingDataArray.add(importDataModel);
							
							//Export readings
							DayBillingDataDto exportDataModel = new DayBillingDataDto();
							
							exportDataModel.setReading(round(estExpReading,1));
							exportDataModel.setBandmap("2");
							exportDataModel.setMeterBandMapSequence("Export");
							exportDataModel.setMeterIndex("2.8.0");
							exportDataModel.setCategory(category);
							exportDataModel.setDayEnergy(exportDiff);
							exportDataModel.setEstimated(isEstimated);
							
							billingDataArray.add(exportDataModel);
							
							meterReadingModel.setMeterDataDTOs(billingDataArray);
							meterReadingsArray.add(meterReadingModel);
						}
					}
					LOG.info("Successfully fetched daily billing records for {} from {} to {}",meterSerial,startDateTime,endDateTime);
				
				}else {
					LOG.info("No daily billing records found for {} from {} to {}",meterSerial,startDateTime,endDateTime);
				}
			}catch (Exception ex) {
				LOG.error("Error in fetching day billing records for {} as {}",meterSerial,ex.toString());
			}
		}
		return meterReadingsArray;
	}
	
	
	
	//Generate bulk meter response
	public List<DayBillingReadingsDto> generateBulkMeterResponse(String meterSerial,String category,String startDateTime,String endDateTime) {

		List<DayBillingReadingsDto> meterReadingsArray = new ArrayList<>();
		
		if (meterSerial.length()>=8) {
			
			try {
				
				Calendar calendarDate = Calendar.getInstance();
				Date date=new SimpleDateFormat("yyyy-MM-dd").parse(startDateTime);
		        calendarDate.setTime(date);
		        
		        int current_month=calendarDate.get(Calendar.MONTH)+1;
				int current_year=calendarDate.get(Calendar.YEAR);
				
				//when month<October, month will have one digit (1 for January)
				final String empty = "";
				String proper_current_month = (current_month < 10 ? "0" : empty) + current_month;
				
				String table=String.valueOf(current_year)+proper_current_month;		
				
		        calendarDate.add(Calendar.DATE, +1);
		        
				String requiredDate= startDateTime.split(" ")[0];
				
				
				Integer meterId = Integer.valueOf(meterSerial);						
				String correctedMeterSerial = "0000"+String.valueOf(meterId);

				//Populate the dates hashmap with relavant dates
				HashMap<String,DbDataDto> dailyUsageMap = new HashMap<String,DbDataDto>();
				List<String> allTimeArray = OtherUtils.timeSlots;
				
				List<String> timeArray = new ArrayList<>();
				for (int i = 0; i < (allTimeArray.size()); i++) { 
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
					String createdDateTime = requiredDate +" "+allTimeArray.get(i);
					LocalDateTime createdLocalDateTime = LocalDateTime.parse(createdDateTime, formatter);
					
					LocalDateTime startLocalDateTime = LocalDateTime.parse(startDateTime, formatter);
					LocalDateTime endLocalDateTime = LocalDateTime.parse(endDateTime, formatter);

					if ((createdLocalDateTime.isAfter(startLocalDateTime) || createdLocalDateTime.isEqual(startLocalDateTime)) && (createdLocalDateTime.isBefore(endLocalDateTime) || createdLocalDateTime.isEqual(endLocalDateTime))) {
						timeArray.add(allTimeArray.get(i));
					}
				}
		
				
				//Since there can be duplicates in db filter them out and create new array
			    List<DbDataDto> mainDataArray = new ArrayList<>();
			    
			    List<DbDataDto> dbDataArray =jdbcRespository.fetchBulkProfileData(table,startDateTime,endDateTime, correctedMeterSerial);

				for (int i = 0; i < (dbDataArray.size()); i++) { 
					if (!dailyUsageMap.containsKey(dbDataArray.get(i).getDate()+" "+dbDataArray.get(i).getTime())) {
						dailyUsageMap.put(dbDataArray.get(i).getDate()+" "+dbDataArray.get(i).getTime(), dbDataArray.get(i));
						mainDataArray.add(dbDataArray.get(i));
					}				    
				}
				
				
				//Add data from AMI if no data a
				if (dbDataArray.isEmpty()) {
					
					LocalDateTime localDateTime1 = LocalDateTime.parse(startDateTime,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
					long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
					
					LocalDateTime localDateTime2 = LocalDateTime.parse(endDateTime,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
					long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
					
					List<AmiDataModel> profileData = amiService.downloadProfileData(0, 2, String.valueOf(instant1), String.valueOf(instant2), "&obis=LP", "&serial="+correctedMeterSerial);
					
					MeterDataQueueModel profileModel = new MeterDataQueueModel();
					profileModel.setAmiDataArray(profileData);	
					
					profileModel.setTableName(table);

					//Add new data to db
					submitLPDataToDbQueue(profileModel);
					
					for (int j = 0; j < (profileData.size()); j++) {
						
						DbDataDto mainDataModel = new DbDataDto();
						
						mainDataModel.setExportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_2.8.0")));
						mainDataModel.setImportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_1.8.0")));
						mainDataModel.setDemand(Float.valueOf(profileData.get(j).getReqData().optString("LP_9.5.0")));
						mainDataModel.setDate(profileData.get(j).getReqData().optString("0.9.2_0"));
						mainDataModel.setTime(profileData.get(j).getReqData().optString("0.9.1_0"));
						dailyUsageMap.put(profileData.get(j).getReqData().optString("0.9.2_0")+" "+profileData.get(j).getReqData().optString("0.9.1_0"), mainDataModel);
						mainDataArray.add(mainDataModel);
					}
				}
				
				
				
				if (mainDataArray.size()> 0) {
					
					for (int n = 0; n < (timeArray.size()); n++) {
						
						if (!dailyUsageMap.containsKey(requiredDate+" "+timeArray.get(n))) {
							
							String previousdayStr=requiredDate+" "+timeArray.get(n);
							String currentdayStr=requiredDate+" "+timeArray.get(n);
							
							LocalDateTime localDateTime1 = LocalDateTime.parse(previousdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
							long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
							
							LocalDateTime localDateTime2 = LocalDateTime.parse(currentdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
							long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();

							
							List<AmiDataModel> profileData = amiService.downloadProfileData(0, 2, String.valueOf(instant1), String.valueOf(instant2), "&obis=LP", "&serial="+correctedMeterSerial);
							
							MeterDataQueueModel profileModel = new MeterDataQueueModel();
							profileModel.setAmiDataArray(profileData);	
							
							profileModel.setTableName(table);

							//Add new data to db
							submitLPDataToDbQueue(profileModel);
							
							for (int j = 0; j < (profileData.size()); j++) {
								
								DbDataDto mainDataModel = new DbDataDto();
								mainDataModel.setTime(timeArray.get(n));
								mainDataModel.setExportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_2.8.0")));
								mainDataModel.setImportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_1.8.0")));
								mainDataModel.setDemand(Float.valueOf(profileData.get(j).getReqData().optString("LP_9.5.0")));
								mainDataModel.setDate(requiredDate);
								dailyUsageMap.put(requiredDate+" "+timeArray.get(n), mainDataModel);
								
								mainDataArray.add(mainDataModel);
							}
						}
					}
					
										
					//Get values per each date
					for (int n = 1; n < (timeArray.size()); n++) {
						
						String selectedTime = timeArray.get(n);
						
						DayBillingReadingsDto meterReadingModel = new DayBillingReadingsDto();
						
						meterReadingModel.setCategory(category);
						meterReadingModel.setMeterID("LECO"+meterSerial);						
						meterReadingModel.setReadDate(requiredDate);
						meterReadingModel.setReadTime(selectedTime);
						
						for (int i = 0; i < (mainDataArray.size()); i++) {
							
							if (selectedTime.equals(mainDataArray.get(i).getTime())) {

								List<DayBillingDataDto> billingDataArray =  new ArrayList<DayBillingDataDto>();
								
								String importDiff="0";
								String exportDiff="0";
								
								boolean isEstimated = true;
								
								Calendar calendarInstance = Calendar.getInstance();
								Date requiredDatetime =new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").parse(requiredDate+" "+selectedTime);
								calendarInstance.setTime(requiredDatetime);
								
								//Avoid AM PM issue when deducting 15 min
								if (timeArray.get(n).equals("12:15:00") || timeArray.get(n).equals("12:30:00") || timeArray.get(n).equals("12:45:00")) {
									calendarInstance.set( Calendar.AM_PM, Calendar.PM );
									calendarInstance.add(Calendar.MINUTE, -15);
									calendarInstance.set( Calendar.AM_PM, Calendar.PM );
									
								}else if (timeArray.get(n).equals("12:00:00")) {
									calendarInstance.set( Calendar.AM_PM, Calendar.PM );
									calendarInstance.add(Calendar.MINUTE, -15);
									calendarInstance.set( Calendar.AM_PM, Calendar.AM );
								}else {
									calendarInstance.add(Calendar.MINUTE, -15);
								}
								
								SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
								String energyDateTime = simpleDateFormat.format(calendarInstance.getTime());

								if(dailyUsageMap.get(energyDateTime)!=null) {

									float previousImportEnergy = dailyUsageMap.get(energyDateTime).getImportTotal();
									importDiff = round(Double.valueOf(mainDataArray.get(i).getImportTotal()-previousImportEnergy),1);	
									
									float previousExportEnergy = dailyUsageMap.get(energyDateTime).getExportTotal();
									exportDiff = round(Double.valueOf(mainDataArray.get(i).getExportTotal()-previousExportEnergy),1);	
								
									isEstimated = false;							
								}
								
								//Import readings
								DayBillingDataDto importDataModel = new DayBillingDataDto();
								
								importDataModel.setReading(round(mainDataArray.get(i).getImportTotal(),1));
								importDataModel.setBandmap("1");
								importDataModel.setMeterBandMapSequence("Import");
								importDataModel.setMeterIndex("1.8.0");
								importDataModel.setCategory(category);
								importDataModel.setDayEnergy(importDiff);
								importDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(importDataModel);
								
								//Export readings
								DayBillingDataDto exportDataModel = new DayBillingDataDto();
								
								exportDataModel.setReading(round(mainDataArray.get(i).getExportTotal(),1));
								exportDataModel.setBandmap("2");
								exportDataModel.setMeterBandMapSequence("Export");
								exportDataModel.setMeterIndex("2.8.0");
								exportDataModel.setCategory(category);
								exportDataModel.setDayEnergy(exportDiff);
								exportDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(exportDataModel);
								
								
								//Demand readings
								DayBillingDataDto demandDataModel = new DayBillingDataDto();
								
								demandDataModel.setReading(round(mainDataArray.get(i).getDemand(),1));
								demandDataModel.setBandmap("3");
								demandDataModel.setMeterBandMapSequence("Avg Import Demand");
								demandDataModel.setMeterIndex("9.5.0");
								demandDataModel.setCategory(category);
								demandDataModel.setDayEnergy(round(mainDataArray.get(i).getDemand(),1));
								demandDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(demandDataModel);
								
								meterReadingModel.setMeterDataDTOs(billingDataArray);
								meterReadingsArray.add(meterReadingModel);
								break;
							}	
						}
					}
					LOG.info("Successfully fetched LP records for {} for {}",meterSerial,requiredDate);
				
				}else {
					LOG.info("No daily LP records found for {} for {}",meterSerial,requiredDate);
				}
				
			}catch (Exception ex) {
				LOG.error("Error in fetching LP records for {} as {}",meterSerial,ex);
			}
		}
		return meterReadingsArray;
	}
	
	//Get last month 1 day before today
	private String getLastMonthString() {
		final Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MONTH, -1);
	    cal.add(Calendar.DATE, -1);
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(cal.getTime());
	}
	
	//Get yesterday
	private String getThisMonthString() {
		final Calendar cal = Calendar.getInstance();
	    cal.add(Calendar.DATE, -1);
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(cal.getTime());
	}
	
	private String getYesterdayDateString() {
		final Calendar cal = Calendar.getInstance();
	    cal.add(Calendar.DATE, -1);
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(cal.getTime());
	}
	
	private String getTodayDateString() {
		final Calendar cal = Calendar.getInstance();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(cal.getTime());
	}
	
	//Fetch daily billing records for API
	public DailyBillingResponseDto fetchDayBillingRecords(String accountNo,Map<String,String> requestParams) throws SQLException, ParseException {
		
		DailyBillingResponseDto responseModel = new DailyBillingResponseDto();
		List<DayBillingReadingsDto> primaryMeterReadingsArray = new ArrayList<>();
		List<DayBillingReadingsDto> secondaryMeterReadingsArray = new ArrayList<>();
		List<MeterInfoDto> meterSerials = new ArrayList<>();
		
		//category=1 for bulk
		//category=2 for normal
		String category="2";
		
		String startTimestamp = requestParams.get("startTs");
		String endTimestamp = requestParams.get("endTs");
		
		//If start and end is defined
		if (startTimestamp!=null && endTimestamp!=null) {
			
			ZoneId zoneId = ZoneId.of("Asia/Colombo");
			
			Instant startInstant = Instant.ofEpochMilli(Long.valueOf(startTimestamp));
			Instant endInstant = Instant.ofEpochMilli(Long.valueOf(endTimestamp));
			
			LocalDateTime startLocalDateTime = startInstant.atZone(zoneId).toLocalDateTime();
			LocalDateTime endLocalDateTime = endInstant.atZone(zoneId).toLocalDateTime();
			
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");;

			String startDateTime = startLocalDateTime.format(dateTimeFormatter);
			String endDateTime = endLocalDateTime.format(dateTimeFormatter);
			
			String startDate = startDateTime.split(" ")[0];
			String endDate = endDateTime.split(" ")[0];

			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			
			LocalDate startLocaldate = LocalDate.parse(startDate, formatter);
			LocalDate endLocaldate = LocalDate.parse(endDate, formatter);
			LocalDate availableFromDate = LocalDate.parse(OtherUtils.dataAvailableFrom, formatter);
			
			//Check if data requested is after specified time
			if ( startLocaldate.isAfter(availableFromDate) && endLocaldate.isAfter(availableFromDate)) {
				
				OracleAccountDataModel oracleAccountData = oracleService.getAccountDetails(accountNo);
				
				if (oracleAccountData.isSuccess()) {
					
					String meterSerial = oracleAccountData.getMeterId();
					String genMeterSerial = oracleAccountData.getGenMeterId();
					boolean isBulk = oracleAccountData.isBulk();
					
					//Check if it is a bulk connection
					if (isBulk) {
						
						category="1";
						
						primaryMeterReadingsArray = generateBulkMeterResponse(meterSerial,category,startDateTime,endDateTime);
						
						MeterInfoDto primaryMeterModel = new MeterInfoDto();
						if (primaryMeterReadingsArray.size()>0) {
							primaryMeterModel.setMeterSerial("LECO"+meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(true);
						}else {
							primaryMeterModel.setMeterSerial(meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(false);
						}
						meterSerials.add(primaryMeterModel);
						
						
						MeterInfoDto secondaryMeterModel = new MeterInfoDto();
						if (!genMeterSerial.equals("")) {
							
							secondaryMeterReadingsArray = generateBulkMeterResponse(genMeterSerial,category,startDateTime,endDateTime);
							if (secondaryMeterReadingsArray.size()>0) {
								secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(true);
							}else {
								secondaryMeterModel.setMeterSerial(genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(false);
							}
							
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
							
						}
						meterSerials.add(secondaryMeterModel);
						
						responseModel.setCategory(category);
						responseModel.setMeterReadings(primaryMeterReadingsArray);
						responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
						responseModel.setMeterSerials(meterSerials);
						
						if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
							responseModel.setStatus(200);
						}else {
							responseModel.setStatus(404);
						}					

					}else {
						
						primaryMeterReadingsArray = generateRetailMeterResponse(meterSerial,category,startDate,endDateTime);

						MeterInfoDto primaryMeterModel = new MeterInfoDto();
						if (primaryMeterReadingsArray.size()>0) {
							primaryMeterModel.setMeterSerial("LECO"+meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(true);
						}else {
							primaryMeterModel.setMeterSerial(meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(false);
						}
						meterSerials.add(primaryMeterModel);
						
						
						MeterInfoDto secondaryMeterModel = new MeterInfoDto();
						if (!genMeterSerial.equals("")) {
							
							secondaryMeterReadingsArray = generateRetailMeterResponse(genMeterSerial,category,startDate,endDate);
							if (secondaryMeterReadingsArray.size()>0) {
								secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(true);
							}else {
								secondaryMeterModel.setMeterSerial(genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(false);
							}
							
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
							
						}
						meterSerials.add(secondaryMeterModel);
						
						responseModel.setCategory(category);
						responseModel.setMeterReadings(primaryMeterReadingsArray);
						responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
						responseModel.setMeterSerials(meterSerials);
						
						if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
							responseModel.setStatus(200);
						}else {
							responseModel.setStatus(404);
						}
					}
					

				}else {
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setStatus(404);
					LOG.info("{} is not valid account no",accountNo);
				}
				
				
			//Throw 404 when data requested period is before the specified	
			}else {
				responseModel.setMeterReadings(primaryMeterReadingsArray);
				responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
				responseModel.setStatus(404);
				LOG.info("{} Specified time interval is before {} for account {}",startDateTime+"-"+endDateTime,OtherUtils.dataAvailableFrom,accountNo);
			}
			
			

				
		//When there are no start and end timestamps defined. Use the last 30 days		
		}else {
			
			OracleAccountDataModel oracleAccountData = oracleService.getAccountDetails(accountNo);
			
			if (oracleAccountData.isSuccess()) {
				
				String meterSerial = oracleAccountData.getMeterId();
				String genMeterSerial = oracleAccountData.getGenMeterId();
				boolean isBulk = oracleAccountData.isBulk();
				
				//Check if cusotmer is a bulk consumer
				if (isBulk) {
					
					String startDateTime = getYesterdayDateString()+" 00:00:00";
					String endDateTime = getTodayDateString()+" 00:00:00";
					
					category="1";
					primaryMeterReadingsArray = generateBulkMeterResponse(meterSerial,category,startDateTime,endDateTime);
					
					MeterInfoDto primaryMeterModel = new MeterInfoDto();
					if (primaryMeterReadingsArray.size()>0) {
						primaryMeterModel.setMeterSerial("LECO"+meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(true);
					}else {
						primaryMeterModel.setMeterSerial(meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(false);
					}
					meterSerials.add(primaryMeterModel);
					
					
					MeterInfoDto secondaryMeterModel = new MeterInfoDto();
					if (!genMeterSerial.equals("")) {
						
						secondaryMeterReadingsArray = generateBulkMeterResponse(genMeterSerial,category,startDateTime,endDateTime);
						if (secondaryMeterReadingsArray.size()>0) {
							secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(true);
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
						}
						
					}else {
						secondaryMeterModel.setMeterSerial(genMeterSerial);
						secondaryMeterModel.setPrimarySerial(false);
						secondaryMeterModel.setDataAvailable(false);
						
					}
					meterSerials.add(secondaryMeterModel);
					
					responseModel.setCategory(category);
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setMeterSerials(meterSerials);
					
					if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
						responseModel.setStatus(200);
					}else {
						responseModel.setStatus(404);
					}

				}else {
					
					String startDateTime = getLastMonthString();
					String endDateTime = getThisMonthString();
					
					primaryMeterReadingsArray = generateRetailMeterResponse(meterSerial,category,startDateTime,endDateTime);

					MeterInfoDto primaryMeterModel = new MeterInfoDto();
					if (primaryMeterReadingsArray.size()>0) {
						primaryMeterModel.setMeterSerial("LECO"+meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(true);
					}else {
						primaryMeterModel.setMeterSerial(meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(false);
					}
					meterSerials.add(primaryMeterModel);
					
					
					MeterInfoDto secondaryMeterModel = new MeterInfoDto();
					if (!genMeterSerial.equals("")) {
						
						secondaryMeterReadingsArray = generateRetailMeterResponse(genMeterSerial,category,startDateTime,endDateTime);
						if (secondaryMeterReadingsArray.size()>0) {
							secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(true);
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
						}
						
					}else {
						secondaryMeterModel.setMeterSerial(genMeterSerial);
						secondaryMeterModel.setPrimarySerial(false);
						secondaryMeterModel.setDataAvailable(false);
						
					}
					meterSerials.add(secondaryMeterModel);
					
					responseModel.setCategory(category);
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setMeterSerials(meterSerials);
					
					if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
						responseModel.setStatus(200);
					}else {
						responseModel.setStatus(404);
					}
				}
				
			}else {
				responseModel.setMeterReadings(primaryMeterReadingsArray);
				responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
				responseModel.setStatus(404);
				LOG.info("{} is not valid account no",accountNo);
			}
		}
		return responseModel;
	}
	
	
	
	
	
	
	
	
	//****************To be removed after updating whatsapp chatbot
	
	
	//Old version response for retail meter with MM/dd/yyyy format 
	public DailyBillingResponseDto fetchDayBillingRecordsV1(String accountNo,Map<String,String> requestParams) throws SQLException, ParseException {
		
		DailyBillingResponseDto responseModel = new DailyBillingResponseDto();
		List<DayBillingReadingsDto> primaryMeterReadingsArray = new ArrayList<>();
		List<DayBillingReadingsDto> secondaryMeterReadingsArray = new ArrayList<>();
		List<MeterInfoDto> meterSerials = new ArrayList<>();
		
		//category=1 for bulk
		//category=2 for normal
		String category="2";
		
		String startTimestamp = requestParams.get("startTs");
		String endTimestamp = requestParams.get("endTs");
		
		//If start and end is defined
		if (startTimestamp!=null && endTimestamp!=null) {
			
			ZoneId zoneId = ZoneId.of("Asia/Colombo");
			
			Instant startInstant = Instant.ofEpochMilli(Long.valueOf(startTimestamp));
			Instant endInstant = Instant.ofEpochMilli(Long.valueOf(endTimestamp));
			
			LocalDateTime startLocalDateTime = startInstant.atZone(zoneId).toLocalDateTime();
			LocalDateTime endLocalDateTime = endInstant.atZone(zoneId).toLocalDateTime();
			
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");;

			String startDateTime = startLocalDateTime.format(dateTimeFormatter);
			String endDateTime = endLocalDateTime.format(dateTimeFormatter);
			
			String startDate = startDateTime.split(" ")[0];
			String endDate = endDateTime.split(" ")[0];

			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			
			LocalDate startLocaldate = LocalDate.parse(startDate, formatter);
			LocalDate endLocaldate = LocalDate.parse(endDate, formatter);
			LocalDate availableFromDate = LocalDate.parse(OtherUtils.dataAvailableFrom, formatter);
			
			//Check if data requested is after specified time
			if ( startLocaldate.isAfter(availableFromDate) && endLocaldate.isAfter(availableFromDate)) {
				
				OracleAccountDataModel oracleAccountData = oracleService.getAccountDetails(accountNo);
				
				if (oracleAccountData.isSuccess()) {
					
					String meterSerial = oracleAccountData.getMeterId();
					String genMeterSerial = oracleAccountData.getGenMeterId();
					boolean isBulk = oracleAccountData.isBulk();
					
					//Check if it is a bulk connection
					if (isBulk) {
						
						category="1";
						
						primaryMeterReadingsArray = generateBulkMeterResponse(meterSerial,category,startDateTime,endDateTime);
						
						MeterInfoDto primaryMeterModel = new MeterInfoDto();
						if (primaryMeterReadingsArray.size()>0) {
							primaryMeterModel.setMeterSerial("LECO"+meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(true);
						}else {
							primaryMeterModel.setMeterSerial(meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(false);
						}
						meterSerials.add(primaryMeterModel);
						
						
						MeterInfoDto secondaryMeterModel = new MeterInfoDto();
						if (!genMeterSerial.equals("")) {
							
							secondaryMeterReadingsArray = generateBulkMeterResponse(genMeterSerial,category,startDateTime,endDateTime);
							if (secondaryMeterReadingsArray.size()>0) {
								secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(true);
							}else {
								secondaryMeterModel.setMeterSerial(genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(false);
							}
							
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
							
						}
						meterSerials.add(secondaryMeterModel);
						
						responseModel.setCategory(category);
						responseModel.setMeterReadings(primaryMeterReadingsArray);
						responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
						responseModel.setMeterSerials(meterSerials);
						
						if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
							responseModel.setStatus(200);
						}else {
							responseModel.setStatus(404);
						}					

					}else {
						
						primaryMeterReadingsArray = generateRetailMeterResponseV1(meterSerial,category,startDate,endDateTime);

						MeterInfoDto primaryMeterModel = new MeterInfoDto();
						if (primaryMeterReadingsArray.size()>0) {
							primaryMeterModel.setMeterSerial("LECO"+meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(true);
						}else {
							primaryMeterModel.setMeterSerial(meterSerial);
							primaryMeterModel.setPrimarySerial(true);
							primaryMeterModel.setDataAvailable(false);
						}
						meterSerials.add(primaryMeterModel);
						
						
						MeterInfoDto secondaryMeterModel = new MeterInfoDto();
						if (!genMeterSerial.equals("")) {
							
							secondaryMeterReadingsArray = generateRetailMeterResponseV1(genMeterSerial,category,startDate,endDate);
							if (secondaryMeterReadingsArray.size()>0) {
								secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(true);
							}else {
								secondaryMeterModel.setMeterSerial(genMeterSerial);
								secondaryMeterModel.setPrimarySerial(false);
								secondaryMeterModel.setDataAvailable(false);
							}
							
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
							
						}
						meterSerials.add(secondaryMeterModel);
						
						responseModel.setCategory(category);
						responseModel.setMeterReadings(primaryMeterReadingsArray);
						responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
						responseModel.setMeterSerials(meterSerials);
						
						if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
							responseModel.setStatus(200);
						}else {
							responseModel.setStatus(404);
						}
					}
					

				}else {
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setStatus(404);
					LOG.info("{} is not valid account no",accountNo);
				}
				
				
			//Throw 404 when data requested period is before the specified	
			}else {
				responseModel.setMeterReadings(primaryMeterReadingsArray);
				responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
				responseModel.setStatus(404);
				LOG.info("{} Specified time interval is before {} for account {}",startDateTime+"-"+endDateTime,OtherUtils.dataAvailableFrom,accountNo);
			}
			
			

				
		//When there are no start and end timestamps defined. Use the last 30 days		
		}else {
			
			OracleAccountDataModel oracleAccountData = oracleService.getAccountDetails(accountNo);
			
			if (oracleAccountData.isSuccess()) {
				
				String meterSerial = oracleAccountData.getMeterId();
				String genMeterSerial = oracleAccountData.getGenMeterId();
				boolean isBulk = oracleAccountData.isBulk();
				
				//Check if cusotmer is a bulk consumer
				if (isBulk) {
					
					String startDateTime = getYesterdayDateString()+" 00:00:00";
					String endDateTime = getTodayDateString()+" 00:00:00";
					
					category="1";
					primaryMeterReadingsArray = generateBulkMeterResponse(meterSerial,category,startDateTime,endDateTime);
					
					MeterInfoDto primaryMeterModel = new MeterInfoDto();
					if (primaryMeterReadingsArray.size()>0) {
						primaryMeterModel.setMeterSerial("LECO"+meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(true);
					}else {
						primaryMeterModel.setMeterSerial(meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(false);
					}
					meterSerials.add(primaryMeterModel);
					
					
					MeterInfoDto secondaryMeterModel = new MeterInfoDto();
					if (!genMeterSerial.equals("")) {
						
						secondaryMeterReadingsArray = generateBulkMeterResponse(genMeterSerial,category,startDateTime,endDateTime);
						if (secondaryMeterReadingsArray.size()>0) {
							secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(true);
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
						}
						
					}else {
						secondaryMeterModel.setMeterSerial(genMeterSerial);
						secondaryMeterModel.setPrimarySerial(false);
						secondaryMeterModel.setDataAvailable(false);
						
					}
					meterSerials.add(secondaryMeterModel);
					
					responseModel.setCategory(category);
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setMeterSerials(meterSerials);
					
					if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
						responseModel.setStatus(200);
					}else {
						responseModel.setStatus(404);
					}

				}else {
					
					String startDateTime = getLastMonthString();
					String endDateTime = getThisMonthString();
					
					primaryMeterReadingsArray = generateRetailMeterResponseV1(meterSerial,category,startDateTime,endDateTime);

					MeterInfoDto primaryMeterModel = new MeterInfoDto();
					if (primaryMeterReadingsArray.size()>0) {
						primaryMeterModel.setMeterSerial("LECO"+meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(true);
					}else {
						primaryMeterModel.setMeterSerial(meterSerial);
						primaryMeterModel.setPrimarySerial(true);
						primaryMeterModel.setDataAvailable(false);
					}
					meterSerials.add(primaryMeterModel);
					
					
					MeterInfoDto secondaryMeterModel = new MeterInfoDto();
					if (!genMeterSerial.equals("")) {
						
						secondaryMeterReadingsArray = generateRetailMeterResponseV1(genMeterSerial,category,startDateTime,endDateTime);
						if (secondaryMeterReadingsArray.size()>0) {
							secondaryMeterModel.setMeterSerial("LECO"+genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(true);
						}else {
							secondaryMeterModel.setMeterSerial(genMeterSerial);
							secondaryMeterModel.setPrimarySerial(false);
							secondaryMeterModel.setDataAvailable(false);
						}
						
					}else {
						secondaryMeterModel.setMeterSerial(genMeterSerial);
						secondaryMeterModel.setPrimarySerial(false);
						secondaryMeterModel.setDataAvailable(false);
						
					}
					meterSerials.add(secondaryMeterModel);
					
					responseModel.setCategory(category);
					responseModel.setMeterReadings(primaryMeterReadingsArray);
					responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
					responseModel.setMeterSerials(meterSerials);
					
					if (primaryMeterReadingsArray.size()>0 || secondaryMeterReadingsArray.size()>0) {
						responseModel.setStatus(200);
					}else {
						responseModel.setStatus(404);
					}
				}
				
			}else {
				responseModel.setMeterReadings(primaryMeterReadingsArray);
				responseModel.setSecondaryMeterReadings(secondaryMeterReadingsArray);
				responseModel.setStatus(404);
				LOG.info("{} is not valid account no",accountNo);
			}
		}
		return responseModel;
	}
	
	
	public List<DayBillingReadingsDto> generateRetailMeterResponseV1(String meterSerial,String category,String startDateTime,String endDateTime) {
		
		String dbDateFormat = "yyyy-MM-dd";

		List<DayBillingReadingsDto> meterReadingsArray = new ArrayList<>();
		
		if (meterSerial.length()>=8) {
			
			try {
				Integer meterId = Integer.valueOf(meterSerial);						
				String correctedMeterSerial = "0000"+String.valueOf(meterId);

				String startMonth = startDateTime.split("-")[1];
				String startYear = startDateTime.split("-")[0];
				
				String endMonth = endDateTime.split("-")[1];
				String endYear = endDateTime.split("-")[0];
				
				//Pupulate the dates hashmap with relavant dates
				HashMap<String,DbDataDto> dailyUsageMap = new HashMap<String,DbDataDto>();
				List<String> datesArray = new ArrayList<>();
				
				SimpleDateFormat df = new SimpleDateFormat(dbDateFormat);
				Date localStartDate = df.parse(startDateTime);
				Date localEndDate = df.parse(endDateTime);
				
				Calendar calendar = new GregorianCalendar();
			    calendar.setTime(localStartDate);

			    while (calendar.getTime().before(localEndDate)){
			        Date result = calendar.getTime();
			        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			        datesArray.add(dateFormat.format(result));
			        calendar.add(Calendar.DATE, 1);
			    }
				
			    List<DbDataDto> mainDataArray =jdbcRespository.fetchDayBillingData(startYear+startMonth, endYear+endMonth, correctedMeterSerial);
				
				for (int i = 0; i < (mainDataArray.size()); i++) { 
					dailyUsageMap.put(mainDataArray.get(i).getDate(), mainDataArray.get(i));
			    }
				
				if (mainDataArray.size()> 0) {
					
					//Addd data from AMI for missing ones
					for (int n = 0; n < (datesArray.size()); n++) {
						
						if (!dailyUsageMap.containsKey(datesArray.get(n))) {
							
							Calendar calendarDate = Calendar.getInstance();
							Date date=new SimpleDateFormat("yyyy-MM-dd").parse(datesArray.get(n));
					        calendarDate.setTime(date);
					        calendarDate.add(Calendar.DATE, +1);
					        
					        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
							String previousdayStr=dateFormat.format(calendarDate.getTime())+" 00:00:00:000";
							String currentdayStr=dateFormat.format(calendarDate.getTime())+" 23:59:59:000";
							
							LocalDateTime localDateTime1 = LocalDateTime.parse(previousdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
							long instant1 = (localDateTime1.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();
							
							LocalDateTime localDateTime2 = LocalDateTime.parse(currentdayStr,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS"));
							long instant2 = (localDateTime2.atZone(ZoneId.systemDefault()).toInstant()).toEpochMilli();

							
							List<AmiDataModel> profileData = amiService.downloadProfileData(0, 2, String.valueOf(instant1), String.valueOf(instant2), "&obis=DBE", "&serial="+correctedMeterSerial);
							
							MeterDataQueueModel profileModel = new MeterDataQueueModel();
							profileModel.setAmiDataArray(profileData);
							
							
					        int current_month=calendarDate.get(Calendar.MONTH)+1;
							int current_year=calendarDate.get(Calendar.YEAR);
							
							//when month<October, month will have one digit (1 for January)
							final String empty = "";
							String proper_current_month = (current_month < 10 ? "0" : empty) + current_month;
							
							String table=String.valueOf(current_year)+proper_current_month;		
							
							profileModel.setTableName(table);

							submitDayBillingDataToDbQueue(profileModel);
							
							for (int j = 0; j < (profileData.size()); j++) {
								DbDataDto mainDataModel = new DbDataDto();
								mainDataModel.setDate(datesArray.get(n));
								mainDataModel.setExportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_2.8.0")));
								mainDataModel.setImportTotal(Float.valueOf(profileData.get(j).getReqData().optString("LP_1.8.0")));
								dailyUsageMap.put(datesArray.get(n), mainDataModel);
								mainDataArray.add(mainDataModel);
							}
						}
					}
					
					//Calculate estimated energy
					float estImpEnergy=0;
					float estExpEnergy=0;
					int recordCount=0;
					
					for (int i = 0; i < (mainDataArray.size()); i++) {
				        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						String energyDate =LocalDate.parse(mainDataArray.get(i).getDate(),formatter).minusDays(1).toString();  

						if(dailyUsageMap.get(energyDate)!= null) {
							float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
							float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
							
							recordCount+= 1;							
							estImpEnergy+=(mainDataArray.get(i).getImportTotal()-previousImportEnergy);
							estExpEnergy+=(mainDataArray.get(i).getExportTotal()-previousExportEnergy);
						}
					}
					estImpEnergy=estImpEnergy/recordCount;
					estExpEnergy=estExpEnergy/recordCount;
										
					//Get values per each date
					for (int n = 0; n < (datesArray.size()); n++) {
						
						String selectedDay = datesArray.get(n);
						
						//Added for old api date format
				        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

				        LocalDate date = LocalDate.parse(selectedDay, inputFormatter);
				        String changedSelectedDay = date.format(outputFormatter);
				        
						
						boolean isDataAvailable=false;
						
						DayBillingReadingsDto meterReadingModel = new DayBillingReadingsDto();
						
						meterReadingModel.setCategory(category);
						meterReadingModel.setMeterID("LECO"+meterSerial);						
						meterReadingModel.setReadDate(changedSelectedDay);
						meterReadingModel.setReadTime("12.00PM");
						
						for (int i = 0; i < (mainDataArray.size()); i++) {
							if (selectedDay.equals(mainDataArray.get(i).getDate())) {
								
								isDataAvailable = true;

								List<DayBillingDataDto> billingDataArray =  new ArrayList<DayBillingDataDto>();
								
								String importDiff=round(Double.valueOf(estImpEnergy),1);
								String exportDiff=round(Double.valueOf(estExpEnergy),1);
								boolean isEstimated = true;
								
								DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								String energyDate =LocalDate.parse(mainDataArray.get(i).getDate(),formatter).minusDays(1).toString();  

								if(dailyUsageMap.get(energyDate)!=null) {
									float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
									importDiff = round(Double.valueOf(mainDataArray.get(i).getImportTotal()-previousImportEnergy),1);	
									
									float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
									exportDiff = round(Double.valueOf(mainDataArray.get(i).getExportTotal()-previousExportEnergy),1);	
								
									isEstimated = false;							
								}
								
								//Import readings
								DayBillingDataDto importDataModel = new DayBillingDataDto();
								
								importDataModel.setReading(round(mainDataArray.get(i).getImportTotal(),1));
								importDataModel.setBandmap("1");
								importDataModel.setMeterBandMapSequence("Import");
								importDataModel.setMeterIndex("1.8.0");
								importDataModel.setCategory(category);
								importDataModel.setDayEnergy(importDiff);
								importDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(importDataModel);
								
								//Export readings
								DayBillingDataDto exportDataModel = new DayBillingDataDto();
								
								exportDataModel.setReading(round(mainDataArray.get(i).getExportTotal(),1));
								exportDataModel.setBandmap("2");
								exportDataModel.setMeterBandMapSequence("Export");
								exportDataModel.setMeterIndex("2.8.0");
								exportDataModel.setCategory(category);
								exportDataModel.setDayEnergy(exportDiff);
								exportDataModel.setEstimated(isEstimated);
								
								billingDataArray.add(exportDataModel);
								
								meterReadingModel.setMeterDataDTOs(billingDataArray);
								meterReadingsArray.add(meterReadingModel);
								break;
							}	
						}
						
						//When data is not available estimate the values
						if (!isDataAvailable) {
							
							List<DayBillingDataDto> billingDataArray =  new ArrayList<DayBillingDataDto>();
							
							String importDiff=round(Double.valueOf(estImpEnergy),1);
							String exportDiff=round(Double.valueOf(estExpEnergy),1);
							float estImpReading=0;
							float estExpReading=0;
							boolean isEstimated = true;
							
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
							String energyDate =LocalDate.parse(selectedDay,formatter).minusDays(1).toString();  

							if(dailyUsageMap.get(energyDate)!=null) {
								float previousImportEnergy = dailyUsageMap.get(energyDate).getImportTotal();
								float previousExportEnergy = dailyUsageMap.get(energyDate).getExportTotal();
								
								estImpReading=previousImportEnergy+estImpEnergy;
								estExpReading=previousExportEnergy+estExpEnergy;							
							}
							
							//Import readings
							DayBillingDataDto importDataModel = new DayBillingDataDto();
							
							importDataModel.setReading(round(estImpReading,1));
							importDataModel.setBandmap("1");
							importDataModel.setMeterBandMapSequence("Import");
							importDataModel.setMeterIndex("1.8.0");
							importDataModel.setCategory(category);
							importDataModel.setDayEnergy(importDiff);
							importDataModel.setEstimated(isEstimated);
							
							billingDataArray.add(importDataModel);
							
							//Export readings
							DayBillingDataDto exportDataModel = new DayBillingDataDto();
							
							exportDataModel.setReading(round(estExpReading,1));
							exportDataModel.setBandmap("2");
							exportDataModel.setMeterBandMapSequence("Export");
							exportDataModel.setMeterIndex("2.8.0");
							exportDataModel.setCategory(category);
							exportDataModel.setDayEnergy(exportDiff);
							exportDataModel.setEstimated(isEstimated);
							
							billingDataArray.add(exportDataModel);
							
							meterReadingModel.setMeterDataDTOs(billingDataArray);
							meterReadingsArray.add(meterReadingModel);
						}
					}
					LOG.info("Successfully fetched daily billing records for {} from {} to {}",meterSerial,startDateTime,endDateTime);
				
				}else {
					LOG.info("No daily billing records found for {} from {} to {}",meterSerial,startDateTime,endDateTime);
				}
			}catch (Exception ex) {
				LOG.error("Error in fetching day billing records for {} as {}",meterSerial,ex.toString());
			}
		}
		return meterReadingsArray;
	}
	
	
	
	
	
	
	public List<AmiDataModel> fetchDataFromOtherDb(int limit, int offset) {
		
		List<AmiDataModel> responseModel = new ArrayList<>();
		
		String dataFetchsql = "SELECT * from db.PROFILE_READINGS_2025_1 where CUSTOMER_REF IN ('0408455509','0406809007','0406297804','0406426504','0404104305','0400896309','0401108807','0406420410','0406573211','0408101111','0404103711','0403500207','0408170202','0408214510','0408700501','0407423104','0407772805','0408639605','0406339901','0407578402','0404102710','0404102006','0406494308','0404104503','0400680610','0404106703','0404105405','0401929011','0408748010','0408153504','0407773102','0404105207','0404105306','0405671706','0405671805','0405671508','0400896210','0404106802','0404106901','0404104811','0407283107','0404102501','0408733611','0408015905','0502313405','0507796410','0500069504','0500066204','0500064708','0509862210','0509763111','0509338907','0503005305','0500073904','0509478607','0500074003','0500073706','0507367102','0509727108','0507223310','0500067007','0500067810','0500068503','0509030511','0509870801','0508829508','0508473702','0500075510','0507673111','0500071605','0500065907','0508539702','0500064609','0500070406','0510064104','0500073310','0500070703','0506111408','0500065302','0500067304','0508990207','0509696308','0500074410','0500071407','0500067601','0508473603','0507524809','0508282709','0500069009','0602597006','0604057003','0604720809','0604718411','0606582702','0605596409','0602599602','0600659004','0604717905','0602598601','0605902704','0604793101','0605665610','0605255409','0606433003','0606004201','0605132605','0605027401','0600970205','0602604508','0606318405','0604718807','0602601109','0606537701','0605394306','0605671308','0603406903','0604716706','0602597105','0601623902','0605776006','0602603606','0604718510','0604951204','0602595103','0604718609','0602598205','0602600603','0605861201','0602594806','0604351704','0605025806','0605501501','0605491810','0605064801','0605633303','0604447811','0605867801','0603043804','0604717608','0604718708','0604872807','0605787303','0602600207','0605941501','0603410104','0604066309','0605025905','0604718906','0604716101','0604719104','0603496201','0604720611','0600452402','0602603001','0605312103','0604719511','0602600702','0603273110','0602603705','0602595906','0604932405','0602603903','0602596104','0602596005','0706459402','0703323104','0703750311','0703767702','0706456311','0703737606','0701651005','0709044501','0706173501','0701552401','0701479306','0708076105','0704325204','0708585108','0708585306','0708585603','0703272504','0703737903','0703465202','0707714304','0706454903','0700720108','0700519501','0705601908','0702666404','0705322508','0702988605','0704901208','0706455409','0700411503','0705055604','0700941010','0700565206','0703748001','0707103507','0706457411','0701003402','0704705210','0705047607','0707023207','0702177102','0700530204','0707596109','0703729510','0708380607','0706458005','0704612007','0708645102','0706457103','0706816110','0707119303','0706456410','0700527311','0707827406','0702173604','0705055010','0706455607','0708313111','0707086908','0706460601','0705602205','0708503301','0709016803','0705602007','0708015308','0704201410','0701784303','0705054702','0706454001','0702247502','0703752610','0706455002','0706455101','0706445608','0704622611','0708810311','0703242111','0702771806','0703238305') LIMIT "+limit+" OFFSET "+offset;		
		
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
        	Connection connection = DriverManager.getConnection(
        			"jdbc:mysql://10.10.71.45:3306/db?useServerPrepStmts=false&rewriteBatchedStatements=true",
        			"app_user", "leco123");
        	
        	Statement stmt = connection.createStatement();
        	
			ResultSet resultRow = stmt.executeQuery(dataFetchsql);
			
			while (resultRow.next()) {
				
				AmiDataModel dataModel = new AmiDataModel();
				
        		dataModel.setObis(resultRow.getString("OBIS"));
				dataModel.setCategory(resultRow.getString("CATEGORY"));
				dataModel.setSubstationId(resultRow.getString("SUBSTATION_ID"));
				
				try {
					for (int code_index = 0; code_index < AMIConstants.branch_codes.size(); code_index++) {
						if ((resultRow.getString("BRANCH")).equals(AMIConstants.branch_codes.get(code_index))){
							String branch = AMIConstants.branch_names.get(code_index);
							dataModel.setBranch(branch);
							break;
						}
					}
				}catch (Exception ex) {
					dataModel.setBranch("");
				}
				
				try {
					for (int code_index = 0; code_index < AMIConstants.csc_codes.size(); code_index++) {
						if ((resultRow.getString("DEPOT")).equals(AMIConstants.csc_codes.get(code_index))){
							String csc = AMIConstants.csc_names.get(code_index);
							dataModel.setDepot(csc);
							break;
						}
					}
				}catch (Exception ex) {
					dataModel.setDepot("");
				}
				
				try {
					dataModel.setCustomerRef(resultRow.getString("CUSTOMER_REF"));
				}catch (Exception ex) {
					dataModel.setCustomerRef("");
				}
				
				dataModel.setSerial(resultRow.getString("SERIAL"));
				JSONObject reqDataJSONObject = new JSONObject(resultRow.getString("PROFILE_DATA"));
				dataModel.setReqData(reqDataJSONObject);
				
				responseModel.add(dataModel);
			}
			
			stmt.close();
			connection.close();
			
		}catch (Exception ex) {
			LOG.error("Error in fetching lp records from {} to {} as {}",limit,offset,ex.toString());
		}
		return responseModel;
}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	//round decimal value
	public static String round(double value, int places) {
	    if (places < 0) throw new IllegalArgumentException();

	    BigDecimal bd = BigDecimal.valueOf(value);
	    bd = bd.setScale(places, RoundingMode.DOWN);
	    
	    //DecimalFormat decimalFormatter = new DecimalFormat("####.00");
	    //String formattedNumber = decimalFormatter.format(bd.doubleValue());
	    String formattedNumber = String.valueOf((bd.doubleValue()));
	    return formattedNumber;
	}

	

	

	

	

	

	

	

	

	

	
		
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}