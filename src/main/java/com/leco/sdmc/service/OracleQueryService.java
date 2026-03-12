package com.leco.sdmc.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.leco.sdmc.DayBillingModel.OracleAccountDataModel;
import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.repository.JdbcRepository2;
import com.leco.sdmc.util.OracleConstants;


@Service
@Component
public class OracleQueryService {
	
	private static final Logger logger = LoggerFactory.getLogger(OracleQueryService.class);
		
	@Autowired
	JdbcRepository2 jdbcRespository;
	
	//Get consumer account details
	public OracleAccountDataModel  getAccountDetails (String accountNo) {
		return jdbcRespository.getUbsAccountInfo(accountNo, selectQuery(accountNo));
	}
	
	
	
	
	//Insert onlyFirst readings to oracle database
	public void addBillingReadingsToOracle(List<AmiDataModel> historicalReadings) {
		
		int batchSize = 10000;
		int count=0;
		
		try {
			Class.forName(OracleConstants.driver);
	        Connection connection = DriverManager.getConnection(OracleConstants.readingInsertDbURL, OracleConstants.readingInsertDbUsername, OracleConstants.readingInsertDbPassword);
	        connection.setAutoCommit(false);
	        
	        logger.info("Connected to Oracle Database Successfully to insert billing readings");
	        
	        String delete_sql = "delete from UBSPRP.IN004_RMR_CUTOFF";
	        PreparedStatement queryToDeleteTable = connection.prepareStatement(delete_sql);
	        queryToDeleteTable.executeUpdate();
	        queryToDeleteTable.close();
	        
	        String sql = "INSERT INTO UBSPRP.IN004_RMR_CUTOFF (METER_SERIAL_NO,READING_DATE,READING_TYPE_ID,READING_VALUE,READING_UNIT,RESULT_STATUS,ACCOUNT_NO,METER_TIME,SYS_ADDED_DATE) VALUES (?,?,?,?,?,?,?,?,?)";
	        PreparedStatement stmt = connection.prepareStatement(sql);
	        
			for (int i = 0; i < historicalReadings.size(); ++i) {
				
				AmiDataModel dataModel = historicalReadings.get(i);
								
				//Include only billing node meters
				if (dataModel.getNodeType().equals("BILLING")) {
					
					HashMap<String,String> ReadingData = new HashMap<String,String>();
					
					try {
						ReadingData.put("DT-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.1*01_0")),2))+"-kWh");
					}catch(Exception ex) {}

					try {
						ReadingData.put("PK-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.2*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("OP-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.3*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("NN-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.0*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("DT-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.1*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("PK-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.2*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("OP-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.3*01_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("NN-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.0*01_0")),2))+"-kWh");
					}catch(Exception ex) {}	
					
					try {
						ReadingData.put("NN-KV", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("9.6.0*01_0")),2))+"-kVA");
					}catch(Exception ex) {}

					for (String k : ReadingData.keySet()) {
						stmt.setString(1, dataModel.getSerial());
						stmt.setDate(2, java.sql.Date.valueOf(dataModel.getReqData().optString("0.9.2_0").substring(0,8)+"01"));
						stmt.setString(3, k);
						stmt.setString(4, ReadingData.get(k).split("-")[0]);
						stmt.setString(5, ReadingData.get(k).split("-")[1]);
						stmt.setString(6, "1");
						
						//Check if account no length is correct to avoid data insert exceptions
						if (dataModel.getCustomerRef().trim().length()==10) {
							stmt.setString(7, dataModel.getCustomerRef().trim());
						}else {
							stmt.setString(7, "");
						}
						
						stmt.setString(8, "ENT");
						stmt.setTimestamp(9, NowDateTime());
						
						stmt.addBatch();
						if(++count % batchSize == 0) {
			                stmt.executeBatch();
			            }
					}
				}

			 }
			stmt.executeBatch();
			stmt.close();
			connection.close();
			logger.info("Successfully inserted data to Oracle DB and closed db connection");
			
		}catch(Exception ex) {
			logger.info("Error in inserting data to Oracle db as {}",ex);
		}
	}
	
	
	
	
	//Add daly readings to Oracle db
	public void addDailyReadingsToOracle(List<AmiDataModel> historicalReadings) {
		
		int batchSize = 10000;
		int count=0;
		
		try {
			Class.forName(OracleConstants.driver);
	        Connection connection = DriverManager.getConnection(OracleConstants.readingInsertDbURL, OracleConstants.readingInsertDbUsername, OracleConstants.readingInsertDbPassword);
	        connection.setAutoCommit(false);
	        
	        logger.info("Connected to Oracle Database Successfully to insert daily readings");
	        
	        String sql = "INSERT INTO UBSPRP.MR001_ENT (METER_SERIAL_NO,READING_DATE,READING_TYPE_ID,READING_VALUE,READING_UNIT,RESULT_STATUS,ACCOUNT_NO,METER_TIME,SYS_ADDED_DATE) VALUES (?,?,?,?,?,?,?,?,?)";
	        PreparedStatement stmt = connection.prepareStatement(sql);
	        
			for (int i = 0; i < historicalReadings.size(); ++i) {
				
				AmiDataModel dataModel = historicalReadings.get(i);
								
				//Include only billing node meters
				if (dataModel.getNodeType().equals("BILLING")) {
					
					HashMap<String,String> ReadingData = new HashMap<String,String>();
					
					try {
						ReadingData.put("DT-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.1_0")),2))+"-kWh");
					}catch(Exception ex) {}

					try {
						ReadingData.put("PK-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.2_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("OP-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.3_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("NN-IP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("1.8.0_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("DT-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.1_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("PK-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.2_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("OP-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.3_0")),2))+"-kWh");
					}catch(Exception ex) {}
					
					try {
						ReadingData.put("NN-EP", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("2.8.0_0")),2))+"-kWh");
					}catch(Exception ex) {}	
					
					try {
						ReadingData.put("NN-KV", String.valueOf(OracleConstants.round(Float.valueOf(dataModel.getReqData().optString("9.6.0_0")),2))+"-kVA");
					}catch(Exception ex) {}
						

					for (String k : ReadingData.keySet()) {
						stmt.setString(1, dataModel.getSerial());
						stmt.setTimestamp(2, ReadDate((dataModel.getReqData().optString("0.9.2_0")+" "+dataModel.getReqData().optString("0.9.1_0").substring(0,8))));
						stmt.setString(3, k);
						stmt.setString(4, ReadingData.get(k).split("-")[0]);
						stmt.setString(5, ReadingData.get(k).split("-")[1]);
						stmt.setString(6, "1");
						
						//Check if account no length is correct to avoid data insert exceptions
						if (dataModel.getCustomerRef().trim().length()==10) {
							stmt.setString(7, dataModel.getCustomerRef().trim());
						}else {
							stmt.setString(7, "");
						}
						
						stmt.setString(8, "ENT");
						stmt.setTimestamp(9, NowDateTime());
						
						stmt.addBatch();
						if(++count % batchSize == 0) {
			                stmt.executeBatch();
			            }
					}
				}

			 }
			stmt.executeBatch();
			stmt.close();
			connection.close();
			logger.info("Successfully inserted data to Oracle DB and closed db connection");
			
		}catch(Exception ex) {
			logger.info("Error in inserting data to Oracle db as {}",ex);
		}

	}
	
	//Convert string to datetime
	private Timestamp ReadDate(String ReadDateTime) {
		LocalDateTime ConvertedReadDateTime = LocalDateTime.parse(ReadDateTime,DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		Timestamp timestamp = Timestamp.valueOf(ConvertedReadDateTime);
		return timestamp;
	}
	
	

	//Get current datetime
	private Timestamp NowDateTime() {
		String CurrentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(Calendar.getInstance().getTime());
		Timestamp CurrentTimestamp = Timestamp.valueOf(CurrentDateTime);
        return CurrentTimestamp;
	}
	
	
	
	
	//Select branch based on account no
	public String selectQuery(String accountNo) {
        String branch = accountNo.substring(1, 2);
        switch (branch) {
            case "1":
                return "UBSKT";
            case "2":
                return "UBSKL";
            case "3":
                return "UBSMR";
            case "4":
                return "UBSGL";
            case "5":
                return "UBSKA";
            case "6":
                return "UBSNG";
            case "7":
                return "UBSNU";
            default:
                return null;
        }
    }
	
	
	
	
	
	
	
	
	
}