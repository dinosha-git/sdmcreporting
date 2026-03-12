package com.leco.sdmc.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.leco.sdmc.DayBillingModel.DbDataDto;
import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.model.LPDataModel;
import com.leco.sdmc.model.MeterReqIdUpdateModel;
import com.leco.sdmc.model.MeterStatusUpdateDataModel;
import com.leco.sdmc.model.NmdLPDataModel;
import com.leco.sdmc.model.TransactionEnums;
import com.leco.sdmc.util.AMIConstants;

@Repository
public class JdbcRepository {

	private static final Logger LOG = LoggerFactory.getLogger(JdbcRepository.class); 
	
	
	private final JdbcTemplate jdbcTemplate;
	
	@Autowired
	public JdbcRepository(@Qualifier("jdbcTemplate") JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}
	
	//..............................................Create databases....................................//
	public void createMeterDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS power_meter";
		jdbcTemplate.update(Query);
	}
	
	public void createAssignedMeterDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS assigned_meters";
		jdbcTemplate.update(Query);
	}
	
	public void createNmdProfileDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS nmd_profile";
		jdbcTemplate.update(Query);
	}
	
	public void createLoadProfileDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS load_profile";
		jdbcTemplate.update(Query);
	}
	
	public void createDayBillingDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS day_billing_profile";
		jdbcTemplate.update(Query);
	}
	
	public void createMeterReadingDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS meter_reading";
		jdbcTemplate.update(Query);
	}
	
	public void createBillingReadingDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS billing_reading";
		jdbcTemplate.update(Query);
	}
	
	public void createMeterStatusDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS meter_status";
		jdbcTemplate.update(Query);
	}
	
	public void createRequestDb_Query() {
		String Query ="CREATE DATABASE IF NOT EXISTS requests";
		jdbcTemplate.update(Query);
	}
	
	//............................................Create new tables.......................................//
	
	public void createComInventoryTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS power_meter.module (imei varchar(255) NOT NULL, branch varchar(255) DEFAULT NULL, subtype_id varchar(255) DEFAULT NULL, com_status varchar(255) DEFAULT NULL, PRIMARY KEY (imei))";
		jdbcTemplate.update(Query);
	}
	
	public void createAssignedMeterInventoryTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS assigned_meters."+yearMonth+" (serial varchar(255) NOT NULL, date varchar(255) NOT NULL, branch varchar(255) DEFAULT NULL, subtype_id varchar(255) DEFAULT NULL, meter_status varchar(255) DEFAULT NULL, prev_meter_status varchar(255) DEFAULT NULL,updated_date varchar(255) DEFAULT NULL, PRIMARY KEY (serial,date))";
		jdbcTemplate.update(Query);
	}
	
	public void createMeterInventoryTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS power_meter.meter (serial varchar(255) NOT NULL, req_id varchar(255) DEFAULT NULL,customer_ref varchar(255) DEFAULT NULL, branch varchar(255) DEFAULT NULL, csc varchar(255) DEFAULT NULL, category varchar(255) DEFAULT NULL, node_type varchar(255) DEFAULT NULL, substation_id varchar(255) DEFAULT NULL, pole_id varchar(255) DEFAULT NULL, subtype_id varchar(255) DEFAULT NULL, ebill_status varchar(255) DEFAULT NULL, export_status varchar(255) DEFAULT NULL, imei varchar(255) DEFAULT NULL, meter_status varchar(255) DEFAULT NULL, PRIMARY KEY (serial))";
		jdbcTemplate.update(Query);
	}
	
	//Create tables for NMD profiles
	public void createNmdLoadProfileTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS nmd_profile."+yearMonth+" (serial varchar(255) NOT NULL, customer_ref varchar(255) DEFAULT NULL, obis varchar(255) DEFAULT NULL, category varchar(255) DEFAULT NULL, substation_id varchar(255) DEFAULT NULL, datetime varchar(255) NOT NULL, branch varchar(255) DEFAULT NULL, csc varchar(255) DEFAULT NULL, phase_a_voltage varchar(255) DEFAULT NULL, phase_b_voltage varchar(255) DEFAULT NULL, phase_c_voltage varchar(255) DEFAULT NULL, no_of_interruptions_occurred varchar(255) DEFAULT NULL, no_of_sags_occurred varchar(255) DEFAULT NULL, no_of_swells_occurred varchar(255) DEFAULT NULL, maximum_voltage_occurred varchar(255) DEFAULT NULL, minimum_voltage_occurred varchar(255) DEFAULT NULL, faulty_phases varchar(255) DEFAULT NULL, disturbance_type varchar(255) DEFAULT NULL, duration_of_disturbance varchar(255) DEFAULT NULL, va_during_disturbance varchar(255) DEFAULT NULL, vb_during_disturbance varchar(255) DEFAULT NULL, vc_during_disturbance varchar(255) DEFAULT NULL, PRIMARY KEY (serial,datetime),KEY idx_serial (serial))";
		jdbcTemplate.update(Query);
	}
	
	//Create load profile tables
	public void createLoadProfileTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS load_profile."+yearMonth+" (serial varchar(255) NOT NULL,customer_ref varchar(255) DEFAULT NULL,branch varchar(255) DEFAULT NULL,csc varchar(255) DEFAULT NULL,datetime varchar(255) NOT NULL,avg_import_kw varchar(255) DEFAULT NULL,avg_export_kw varchar(255) DEFAULT NULL,avg_import_kva varchar(255) DEFAULT NULL,avg_export_kva varchar(255) DEFAULT NULL,import_total varchar(255) DEFAULT NULL,export_total varchar(255) DEFAULT NULL,phase_a_current varchar(255) DEFAULT NULL,phase_b_current varchar(255) DEFAULT NULL,phase_c_current varchar(255) DEFAULT NULL,phase_a_voltage varchar(255) DEFAULT NULL,phase_b_voltage varchar(255) DEFAULT NULL,phase_c_voltage varchar(255) DEFAULT NULL,PRIMARY KEY (serial,datetime),KEY idx_serial (serial))";
		jdbcTemplate.update(Query);
	}
	    
	//Create day billing profile tables
	public void createDayBillingTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS day_billing_profile."+yearMonth+" (serial varchar(255) NOT NULL,customer_ref varchar(255) DEFAULT NULL,branch varchar(255) DEFAULT NULL,csc varchar(255) DEFAULT NULL,date varchar(255) NOT NULL,time varchar(255) NOT NULL,import_total varchar(255) DEFAULT NULL,export_total varchar(255) DEFAULT NULL,PRIMARY KEY (serial,date,time),KEY idx_serial (serial))";
		jdbcTemplate.update(Query);
	}
		
	//Create historical reading tables
	public void createHistoricalReadingTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS meter_reading."+yearMonth+" (serial varchar(255) NOT NULL,customer_ref varchar(255) DEFAULT NULL,branch varchar(255) DEFAULT NULL,csc varchar(255) DEFAULT NULL,datetime varchar(255) NOT NULL,import_tr1 varchar(255) DEFAULT null,import_tr2 varchar(255) DEFAULT null,import_tr3 varchar(255) DEFAULT null,import_total varchar(255) DEFAULT null,import_tr1_pv1 varchar(255) DEFAULT null,import_tr2_pv1 varchar(255) DEFAULT null,import_tr3_pv1 varchar(255) DEFAULT null,import_total_pv1 varchar(255) DEFAULT null,export_tr1 varchar(255) DEFAULT null,export_tr2 varchar(255) DEFAULT null,export_tr3 varchar(255) DEFAULT null,export_total varchar(255) DEFAULT null,export_tr1_pv1 varchar(255) DEFAULT null,export_tr2_pv1 varchar(255) DEFAULT null,export_tr3_pv1 varchar(255) DEFAULT null,export_total_pv1 varchar(255) DEFAULT null,import_max_demand varchar(255) DEFAULT null,import_max_demand_pv1 varchar(255) DEFAULT null,export_max_demand varchar(255) DEFAULT null,export_max_demand_pv1 varchar(255) DEFAULT null,phase_a_current varchar(255) DEFAULT null,phase_b_current varchar(255) DEFAULT null,phase_c_current varchar(255) DEFAULT null,phase_a_voltage varchar(255) DEFAULT null,phase_b_voltage varchar(255) DEFAULT null,phase_c_voltage varchar(255) DEFAULT null,PRIMARY KEY (serial,datetime))";
		jdbcTemplate.update(Query);
	}
	
	
	public void createBilingReadingTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS billing_reading."+yearMonth+" (serial varchar(255) NOT NULL,customer_ref varchar(255) DEFAULT NULL,branch varchar(255) DEFAULT NULL,csc varchar(255) DEFAULT NULL,datetime varchar(255) NOT NULL,import_tr1 varchar(255) DEFAULT null,import_tr2 varchar(255) DEFAULT null,import_tr3 varchar(255) DEFAULT null,import_total varchar(255) DEFAULT null,import_tr1_pv1 varchar(255) DEFAULT null,import_tr2_pv1 varchar(255) DEFAULT null,import_tr3_pv1 varchar(255) DEFAULT null,import_total_pv1 varchar(255) DEFAULT null,export_tr1 varchar(255) DEFAULT null,export_tr2 varchar(255) DEFAULT null,export_tr3 varchar(255) DEFAULT null,export_total varchar(255) DEFAULT null,export_tr1_pv1 varchar(255) DEFAULT null,export_tr2_pv1 varchar(255) DEFAULT null,export_tr3_pv1 varchar(255) DEFAULT null,export_total_pv1 varchar(255) DEFAULT null,import_max_demand varchar(255) DEFAULT null,import_max_demand_pv1 varchar(255) DEFAULT null,export_max_demand varchar(255) DEFAULT null,export_max_demand_pv1 varchar(255) DEFAULT null,phase_a_current varchar(255) DEFAULT null,phase_b_current varchar(255) DEFAULT null,phase_c_current varchar(255) DEFAULT null,phase_a_voltage varchar(255) DEFAULT null,phase_b_voltage varchar(255) DEFAULT null,phase_c_voltage varchar(255) DEFAULT null,PRIMARY KEY (serial,datetime))";
		jdbcTemplate.update(Query);
	}
		
	//Create historical meter status tables
	public void createHistoricalMeterStatusTable_Query(String yearMonth) {
		String Query ="CREATE TABLE IF NOT EXISTS meter_status."+yearMonth+" (serial varchar(255) NOT NULL,customer_ref varchar(255) DEFAULT NULL,branch varchar(255) DEFAULT NULL,csc varchar(255) DEFAULT NULL,datetime varchar(255) NOT NULL,sec_switch_reg varchar(255) DEFAULT null,bat_use_counter varchar(255) DEFAULT null,in_bat_voltage varchar(255) DEFAULT null,ex_bat_voltage varchar(255) DEFAULT null,fraud_status varchar(255) DEFAULT null,power_status varchar(255) DEFAULT null,error_object varchar(255) DEFAULT null,alarm_object varchar(255) DEFAULT null,PRIMARY KEY (serial,datetime))";
		jdbcTemplate.update(Query);
	}
	
	//Create meter allocation requests
	public void createMeterRequestTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS requests.meter (req_id varchar(255) NOT NULL,branch varchar(255) DEFAULT NULL,request_date varchar(255) NOT NULL,dispatch_date varchar(255) DEFAULT NULL,req_status varchar(255) DEFAULT null,req_count varchar(255) DEFAULT null,accepted_count varchar(255) DEFAULT null,req_remarks varchar(255) DEFAULT null,req_purpose varchar(255) DEFAULT null,node_type varchar(255) DEFAULT null,sub_type_id varchar(255) DEFAULT null,req_by varchar(255) DEFAULT null,is_completed varchar(255) DEFAULT NULL,PRIMARY KEY (req_id,request_date))";
		jdbcTemplate.update(Query);
	}
	
	//Create com request table
	public void createComRequestTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS requests.module (req_id varchar(255) NOT NULL,branch varchar(255) DEFAULT NULL,request_date varchar(255) NOT NULL,dispatch_date varchar(255) DEFAULT NULL,req_status varchar(255) DEFAULT null,req_count varchar(255) DEFAULT null,accepted_count varchar(255) DEFAULT null,req_remarks varchar(255) DEFAULT null,sub_type_id varchar(255) DEFAULT null,req_by varchar(255) DEFAULT null,PRIMARY KEY (req_id,request_date))";
		jdbcTemplate.update(Query);
	}
	
	
	//Create schedule
	public void createCronTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS power_meter.cron_jobs (operation varchar(255) NOT NULL,cron_expression varchar(255) DEFAULT null,PRIMARY KEY (operation))";
		jdbcTemplate.update(Query);
	}
	
	//Create operation status table
	public void createTransactionsTable_Query() {
		String Query ="CREATE TABLE IF NOT EXISTS power_meter.transactions (id bigint NOT NULL AUTO_INCREMENT,operation varchar(255) DEFAULT NULL,datetime varchar(255) NOT NULL,status varchar(255) DEFAULT null,PRIMARY KEY (id,datetime))";
		jdbcTemplate.update(Query);
	}
	
	//..................................Fetching data..................................................//
	
	//Fetch day billing data
	@Transactional()
	public List<DbDataDto> fetchDayBillingData(String startTs,String endTs, String meterSerial) {

		//String requiredDateFormat = "MM/dd/yyyy";
		//SimpleDateFormat simpleDateFormat = new SimpleDateFormat(requiredDateFormat);
		
		String sql = "SELECT * FROM (SELECT * FROM day_billing_profile."+startTs+" UNION ALL SELECT * FROM day_billing_profile."+endTs+") AS table1  where serial='"+meterSerial +"'";		
		List<DbDataDto> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<DbDataDto>() {
		                @Override
		                public DbDataDto mapRow(ResultSet resultRow, int rowNum) throws SQLException {
		                	DbDataDto mainDataModel = new DbDataDto();
		                	
		                	try {
		                		mainDataModel.setImportTotal(resultRow.getFloat("import_total"));
								mainDataModel.setExportTotal(resultRow.getFloat("export_total"));
								
								//Changed the date to previous when getting data from UBS
						        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								String energyDate =LocalDate.parse(resultRow.getString("date"),formatter).minusDays(1).toString();  
								
								//Date date=new SimpleDateFormat("yyyy-MM-dd").parse(energyDate);  
								mainDataModel.setDate(energyDate);
								
		                	}catch (Exception ex) {}
		                	
		                    return mainDataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	
	//Fetch bulk load profile data
	@Transactional()
	public List<DbDataDto> fetchBulkProfileData(String table,String startTs,String endTs, String meterSerial) {

		
		String sql = "SELECT * FROM load_profile."+table+" where serial='"+meterSerial +"' and datetime >='"+startTs+"' and  datetime <='"+endTs+"'";		

		List<DbDataDto> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<DbDataDto>() {
		                @Override
		                public DbDataDto mapRow(ResultSet resultRow, int rowNum) throws SQLException {
		                	DbDataDto mainDataModel = new DbDataDto();
		                	
		                	try {
		                		mainDataModel.setImportTotal(resultRow.getFloat("import_total"));
								mainDataModel.setExportTotal(resultRow.getFloat("export_total"));
								mainDataModel.setDemand(resultRow.getFloat("avg_import_kva"));
								mainDataModel.setDate(resultRow.getString("datetime").split(" ")[0]);
								mainDataModel.setTime(resultRow.getString("datetime").split(" ")[1]);
								
		                	}catch (Exception ex) {}
		                	
		                    return mainDataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	
	//Fetch data from LP db dumps
	@Transactional()
	public List<AmiDataModel> fetchLPData(String tableName,int limit, int offset) {
		
		String sql = "SELECT * FROM "+tableName+" where CUSTOMER_REF in ('0408455509','0404102611','0406809007','0407773707','0406297804','0406990309','0406426504','0407283008','0404104305','0404104602','0400896309','0408402709','0401108807','0408653003','0406420410','0401174202','0406573211','0400949109','0408101111','0404106505','0404103711','0404106010','0403500207','0405359702','0408170202','0404103403','0408214510','0406387806','0408700501','0408107810','0407423104','0407494901','0407772805','0404107308','0408639605','0408048102','0406339901','0408371810','0407578402','0407431310','0404102710','0406889208','0404102006','0404105603','0406494308','0407467907','0404104503','0405369206','0400680610','0407171402','0404106703','0400896606','0404105405','0408751211','0401929011','0402673205','0408748010','0404105911','0408153504','0407015807','0407773102','0406747209','0404105207','0400897002','0404105306','0400896705','0405671706','0407108702','0405671805','0404102402','0405671508','0400896408','0400896210','0401695701','0404106802','0404101907','0404106901','0405671409','0404104811','0402500406','0407283107','0404105504','0404102501','0404106208','0408733611','0404102908','0408015905','0508510904','0500064807','0502020310','0500067909','0508539801','0500070604','0500070901','0509569907','0508166406','0500072001','0510132711','0500073101','0500072408','0500071110','0501119905','0510135406','0500065104','0500074806','0509690203','0509401805','0500070802','0500074707','0500072606','0508153701','0510061002','0508269707','0500068305','0509014506','0507166902','0510197908','0510071705','0500072309','0500516104','0509001306','0500066908','0500068107','0507786708','0508738109','0500075202','0500074905','0500069702','0500072210','0500064510','0507792901','0602596907','0604900703','0603415406','0603413701','0602940602','0606703603','0606611808','0604716904','0602597809','0602598502','0605043901','0606125410','0600850602','0605225005','0602602605','0606687301','0604923506','0604719808','0602601604','0605984907','0606183303','0602596808','0604716607','0606371909','0605662101','0604718103','0605483901','0602602209','0604715903','0602603507','0605629002','0605999108','0605961906','0604717201','0606494504','0601624210','0604522710','0602604101','0604720105','0602598106','0604716211','0606543806','0605501402','0605519101','0605487102','0605117909','0602600306','0604716508','0605617001','0602600108','0606213608','0605766711','0602602506','0605196504','0606169003','0602599305','0605501303','0605380710','0606274702','0606471008','0602594509','0605023804','0604720006','0601557902','0604956110','0605128601','0604718004','0604797501','0600440907','0604266509','0604716409','0606049411','0602602308','0605286902','0706459402','0706459611','0703323104','0703472209','0703750311','0703275309','0703767702','0705055406','0706456311','0706459204','0703737606','0702196704','0701651005','0705602502','0709044501','0702523602','0706173501','0707686606','0701552401','0705463209','0701479306','0706454606','0708076105','0707500904','0704325204','0704325303','0708585108','0708585207','0708585306','0708585504','0708585603','0708585702','0703272504','0701786602','0703737903','0704751102','0703465202','0700587107','0707714304','0708092209','0706454903','0706727109','0700720108','0700701001','0700519501','0706458203','0705601908','0706639802','0702666404','0704952501','0705322508','0700546506','0702988605','0709177403','0704901208','0706457301','0706455409','0708464702','0700411503','0700565910','0705055604','0702331201','0700941010','0705055109','0700565206','0700856706','0703748001','0707274711','0707103507','0701783907','0706457411','0706454210','0701003402','0700797009','0704705210','0708366010','0705047607','0700525606','0707023207','0707017806','0702177102','0703837101','0700530204','0707858305','0707596109','0705055307','0703729510','0708021611','0708380607','0707569808','0706458005','0708721904','0704612007','0706456806','0708645102','0707645906','0706457103','0702288103','0706816110','0702284803','0707119303','0701346206','0706456410','0706524104','0700527311','0703235203','0707827406','0705602601','0702173604','0706454111','0705055010','0702793905','0706455607','0704297011','0708313111','0701516211','0707086908','0706713106','0706460601','0705602711','0705602205','0707936108','0708503301','0706460304','0709016803','0708247804','0705602007','0704717211','0708015308','0708052708','0704201410','0700940911','0701784303','0706457004','0705054702','0703991607','0706454001','0704006105','0702247502','0706454507','0703752610','0706459908','0706455002','0706459809','0706455101','0707100702','0706445608','0708553010','0704622611','0703750806','0708810311','0704796301','0703242111','0708063807','0702771806','0704755601','0703238305','0700773304') LIMIT "+limit+" OFFSET "+offset;
		
		List<AmiDataModel> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<AmiDataModel>() {
		            	
		                @Override
		                public AmiDataModel mapRow(ResultSet resultRow, int rowNum) {
		                	
		                	AmiDataModel dataModel = new AmiDataModel();
		                	
		                	try {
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
		                	}catch (Exception ex) {
		                		LOG.error("Error in fetching data from {} as {}",tableName,ex.toString());
		                	}
		                    return dataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	//Fetch NMD LP dump data
	@Transactional()
	public List<AmiDataModel> fetchNmdLPData(String tableName,int limit, int offset) {
		
		String sql = "SELECT * FROM "+tableName+" LIMIT "+limit+" OFFSET "+offset;
		
		List<AmiDataModel> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<AmiDataModel>() {
		            	
		                @Override
		                public AmiDataModel mapRow(ResultSet resultRow, int rowNum) {
		                	
		                	AmiDataModel dataModel = new AmiDataModel();
		                	
		                	try {
		                		dataModel.setObis(resultRow.getString("OBIS"));
		                		dataModel.setCategory(resultRow.getString("CATEGORY"));
		                		try {
		                			dataModel.setSubstationId(resultRow.getString("SUBSTATION_ID").trim());
								}catch (Exception ex) {
									dataModel.setSubstationId("");
								}
								
								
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
									dataModel.setCustomerRef(resultRow.getString("CUSTOMER_REF").trim());
								}catch (Exception ex) {
									dataModel.setCustomerRef("");
								}
								
								dataModel.setSerial(resultRow.getString("SERIAL"));
								JSONObject reqDataJSONObject = new JSONObject(resultRow.getString("PROFILE_DATA"));
								dataModel.setReqData(reqDataJSONObject);

								
		                	}catch (Exception ex) {
		                		LOG.error("Error in fetching data from {} as {}",tableName,ex.toString());
		                	}
		                	
		                    return dataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	
	//Fetch lp data from same
	@Transactional()
	public List<LPDataModel> fetchSameLPData(String tableName,int limit, int offset) {
		
		//String sql = "SELECT * FROM "+tableName+" LIMIT "+limit+" OFFSET "+offset;
		String sql = "SELECT t.*,m.substation_id FROM "+tableName+" t INNER JOIN power_meter.meter m ON m.customer_ref =t.customer_ref WHERE m.csc='PITA-KOTTE' LIMIT "+limit+" OFFSET "+offset;
		List<LPDataModel> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<LPDataModel>() {
		            	
		                @Override
		                public LPDataModel mapRow(ResultSet resultRow, int rowNum) {
		                	
		                	LPDataModel dataModel = new LPDataModel();
		                	
		                	try {
		                		dataModel.setSerial(resultRow.getString("serial"));
		                		dataModel.setCustomer_ref(resultRow.getString("customer_ref"));
		                		dataModel.setBranch(resultRow.getString("branch"));
		                		dataModel.setCsc(resultRow.getString("csc"));
		                		dataModel.setTransformer_code(resultRow.getString("substation_id"));
		                		dataModel.setDatetime(resultRow.getString("datetime"));
		                		dataModel.setAvg_import_kw(resultRow.getString("avg_import_kw"));
		                		dataModel.setAvg_export_kw(resultRow.getString("avg_export_kw"));
		                		dataModel.setAvg_import_kva(resultRow.getString("avg_import_kva"));
		                		dataModel.setAvg_export_kva(resultRow.getString("avg_export_kva"));
		                		dataModel.setImport_total(resultRow.getString("import_total"));
		                		dataModel.setExport_total(resultRow.getString("export_total"));
		                		dataModel.setPhase_a_current(resultRow.getString("phase_a_current"));
		                		dataModel.setPhase_b_current(resultRow.getString("phase_b_current"));
		                		dataModel.setPhase_c_current(resultRow.getString("phase_c_current"));
		                		dataModel.setPhase_a_voltage(resultRow.getString("phase_a_voltage"));
		                		dataModel.setPhase_b_voltage(resultRow.getString("phase_b_voltage"));
		                		dataModel.setPhase_c_voltage(resultRow.getString("phase_c_voltage"));
		                			
		                	}catch (Exception ex) {
		                		LOG.error("Error in fetching data from {} as {}",tableName,ex.toString());
		                	}
		                    return dataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	
	@Transactional()
	public List<String> fetchInventory(String tableName,int limit, int offset) {
		String sql = "SELECT * FROM "+tableName+" LIMIT "+limit+" OFFSET "+offset;
		List<String> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<String>() {
		            	
		                @Override
		                public String mapRow(ResultSet resultRow, int rowNum) throws SQLException {
		                	String dataModel = resultRow.getString("serial");
		                    return dataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	@Transactional()
	public List<NmdLPDataModel> fetchSameNmdLPData(String tableName,int limit, int offset) {
		
		String sql = "SELECT * FROM "+tableName+" LIMIT "+limit+" OFFSET "+offset;
		
		List<NmdLPDataModel> mainDataArray = jdbcTemplate.query(
		            sql,
		            new RowMapper<NmdLPDataModel>() {
		            	
		                @Override
		                public NmdLPDataModel mapRow(ResultSet resultRow, int rowNum) {
		                	
		                	NmdLPDataModel dataModel = new NmdLPDataModel();
		                	
		                	try {
		                		dataModel.setSerial(resultRow.getString("serial"));
		                		dataModel.setCustomer_ref(resultRow.getString("customer_ref"));
		                		dataModel.setBranch(resultRow.getString("branch"));
		                		dataModel.setCsc(resultRow.getString("csc"));
		                		dataModel.setCategory(resultRow.getString("category"));
		                		dataModel.setDatetime(resultRow.getString("datetime"));
		                		dataModel.setDisturbance_type(resultRow.getString("disturbance_type"));
		                		dataModel.setDuration_of_disturbance(resultRow.getString("duration_of_disturbance"));
		                		dataModel.setVc_during_disturbance(resultRow.getString("vc_during_disturbance"));
		                		dataModel.setVb_during_disturbance(resultRow.getString("vb_during_disturbance"));
		                		dataModel.setVa_during_disturbance(resultRow.getString("va_during_disturbance"));
		                		dataModel.setSubstation_id(resultRow.getString("substation_id"));
		                		dataModel.setObis(resultRow.getString("obis"));
		                		dataModel.setNo_of_sags_occurred(resultRow.getString("no_of_sags_occurred"));
		                		dataModel.setFaulty_phases(resultRow.getString("faulty_phases"));
		                		dataModel.setMaximum_voltage_occurred(resultRow.getString("maximum_voltage_occurred"));
		                		dataModel.setMinimum_voltage_occurred(resultRow.getString("minimum_voltage_occurred"));
		                		dataModel.setNo_of_interruptions_occurred(resultRow.getString("no_of_interruptions_occurred"));
		                		dataModel.setNo_of_swells_occurred(resultRow.getString("no_of_swells_occurred"));
		                		dataModel.setPhase_a_voltage(resultRow.getString("phase_a_voltage"));
		                		dataModel.setPhase_b_voltage(resultRow.getString("phase_b_voltage"));
		                		dataModel.setPhase_c_voltage(resultRow.getString("phase_c_voltage"));
		                		dataModel.setCategory(resultRow.getString("category"));
		                		dataModel.setDatetime(resultRow.getString("datetime"));
		                			
		                	}catch (Exception ex) {
		                		LOG.error("Error in fetching data from {} as {}",tableName,ex.toString());
		                	}
		                    return dataModel;
		                }
		            }
		        );
		return mainDataArray;
	}
	
	
	

	//Get the status of request in meter allocation table
	public String getMeterAllocationRequestStatus(String reqId) {
        String sql = "SELECT is_completed FROM requests.meter WHERE req_id='"+reqId+"'";
        return jdbcTemplate.queryForObject(sql, String.class);
    }
	
	
	//Get cron schedules for given operation
	@Transactional()
	public String getSavedCronSchedule(String operation) {
		String result ="";
        String sql = "SELECT cron_expression FROM power_meter.cron_jobs WHERE operation='"+operation+"'";
        try {
        	result = jdbcTemplate.queryForObject(sql,String.class);
        }catch (Exception ex) {}
        
        return result;
    }
	
	
	
	//.....................................Inserting/updating data..............................................//

	
	
	//Insert day billing data
	@Transactional()
	public void insertDayBillingRecords(List<AmiDataModel> profileModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO day_billing_profile."+yearMonth+" (serial,customer_ref,branch,csc,date,time,import_total,export_total) values (?,?,?,?,?,?,?,?)";
        
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	stmt.setString(1, profileModel.get(i).getSerial());
				stmt.setString(2, profileModel.get(i).getCustomerRef());
				stmt.setString(3, profileModel.get(i).getBranch());
				stmt.setString(4, profileModel.get(i).getDepot());
				stmt.setString(5, profileModel.get(i).getReqData().optString("0.9.2_0"));//Date
				stmt.setString(6, profileModel.get(i).getReqData().optString("0.9.1_0"));//Time
				stmt.setString(7, profileModel.get(i).getReqData().optString("LP_1.8.0"));//Total Import kWh (kWh)
				stmt.setString(8, profileModel.get(i).getReqData().optString("LP_2.8.0"));//Total Export kWh (kWh)
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
	}
	
	//Insert NMD load profiles
	@Transactional()
	public void insertNmdProfileRecords(List<AmiDataModel> profileModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO nmd_profile."+yearMonth+" (serial,customer_ref,category,obis,substation_id,datetime,branch,csc,phase_a_voltage,phase_b_voltage, phase_c_voltage,no_of_interruptions_occurred,no_of_sags_occurred,no_of_swells_occurred, maximum_voltage_occurred,minimum_voltage_occurred,faulty_phases,disturbance_type,duration_of_disturbance,va_during_disturbance,vb_during_disturbance,vc_during_disturbance) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		//String sql = "INSERT IGNORE INTO nmd_profile.202507 (serial,customer_ref,category,obis,substation_id,datetime,branch,csc,phase_a_voltage,phase_b_voltage, phase_c_voltage,no_of_interruptions_occurred,no_of_sags_occurred,no_of_swells_occurred, maximum_voltage_occurred,minimum_voltage_occurred,faulty_phases,disturbance_type,duration_of_disturbance,va_during_disturbance,vb_during_disturbance,vc_during_disturbance) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	stmt.setString(1, profileModel.get(i).getSerial());
				stmt.setString(2, profileModel.get(i).getCustomerRef());
				stmt.setString(3, profileModel.get(i).getCategory());
				stmt.setString(4, profileModel.get(i).getObis());
				stmt.setString(5, profileModel.get(i).getSubstationId());
				stmt.setString(6, profileModel.get(i).getReqData().optString("0.9.2_0")+" "+profileModel.get(i).getReqData().optString("0.9.1_0"));//Datetime
				stmt.setString(7, profileModel.get(i).getBranch());
				stmt.setString(8, profileModel.get(i).getDepot());
				stmt.setString(9, profileModel.get(i).getReqData().optString("CO_32.7.0"));//Phase A voltage
				stmt.setString(10, profileModel.get(i).getReqData().optString("CO_52.7.0"));//Phase B voltage
				stmt.setString(11, profileModel.get(i).getReqData().optString("CO_72.7.0"));//Phase C voltage
				stmt.setString(12, profileModel.get(i).getReqData().optString("CO_128.40.0"));//no of interruptions occurred
				stmt.setString(13, profileModel.get(i).getReqData().optString("CO_128.32.0"));//no of sags occurred
				stmt.setString(14, profileModel.get(i).getReqData().optString("CO_128.36.0"));//no of swells occurred
				stmt.setString(15, profileModel.get(i).getReqData().optString("CO_12.26.0"));//maximum voltage occurred
				stmt.setString(16, profileModel.get(i).getReqData().optString("CO_12.23.0"));//minimum voltage occurred
				stmt.setString(17, profileModel.get(i).getReqData().optString("CO_128.0.11"));//faulty phases
				stmt.setString(18, profileModel.get(i).getReqData().optString("CO_128.0.12"));//disturbance type
				stmt.setString(19, profileModel.get(i).getReqData().optString("CO_128.0.10"));//duration of disturbance
				stmt.setString(20, profileModel.get(i).getReqData().optString("CO_32.128.0"));//va during disturbance
				stmt.setString(21, profileModel.get(i).getReqData().optString("CO_52.128.0"));//vb during disturbance
				stmt.setString(22, profileModel.get(i).getReqData().optString("CO_72.128.0"));//vc during disturbance
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
	}
	
	//Insert load profiles
	@Transactional()
	public void insertLoadProfileRecords(List<AmiDataModel> profileModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO load_profile."+yearMonth+" (serial,customer_ref,branch,csc,datetime,avg_import_kw,avg_export_kw,avg_import_kva,avg_export_kva,import_total,export_total,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, profileModel.get(i).getSerial()); //Meter Serial
				stmt.setString(2, profileModel.get(i).getCustomerRef());  //Account No
				stmt.setString(3, profileModel.get(i).getBranch()); //Branch
				stmt.setString(4, profileModel.get(i).getDepot()); //CSC
				
				JSONObject profileData = profileModel.get(i).getReqData(); //JSON request
				
				stmt.setString(5, profileData.optString("0.9.2_0") +" "+profileData.optString("0.9.1_0"));//Date Time
				
				stmt.setString(6, profileData.optString("LP_1.5.0"));//Avg. Import kW
				stmt.setString(7, profileData.optString("LP_2.5.0"));//Avg. Export kW
				stmt.setString(8, profileData.optString("LP_9.5.0"));//Avg. Import kVA
				stmt.setString(9, profileData.optString("LP_10.5.0"));//Avg. Export kVA
				stmt.setString(10, profileData.optString("LP_1.8.0"));//Total Import kWh (kWh)
				stmt.setString(11, profileData.optString("LP_2.8.0"));//Total Export kWh (kWh)
				
				try {
					stmt.setString(12, profileData.optString("LP_31.7.0"));//Phase A Inst. Current
				}catch (Exception ex) {
					stmt.setString(12, profileData.optString("LP_11.25.0"));//Phase A Avg Current
				}
				
				
				stmt.setString(13, profileData.optString("LP_51.7.0"));//Phase B Inst. Current
				stmt.setString(14, profileData.optString("LP_71.7.0"));//Phase C Inst. Current
				
				try {
					stmt.setString(15, profileData.optString("LP_32.7.0"));//Phase A Avg Voltage
				}catch (Exception ex) {
					stmt.setString(15, profileData.optString("LP_12.25.0"));//Phase A Avg Voltage
				}

				stmt.setString(16, profileData.optString("LP_52.7.0"));//Phase B Inst. Voltage
				stmt.setString(17, profileData.optString("LP_72.7.0"));//Phase C Inst. Voltage
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
	}
	
	
	//Insert meter readings
	@Transactional()
	public void insertMeterReadingRecords(List<AmiDataModel> readingModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO meter_reading."+yearMonth+" (serial,customer_ref,branch,csc,datetime,import_tr1,import_tr2,import_tr3,import_total,import_tr1_pv1,import_tr2_pv1,import_tr3_pv1,import_total_pv1,export_tr1,export_tr2,export_tr3,export_total,export_tr1_pv1,export_tr2_pv1,export_tr3_pv1,export_total_pv1,import_max_demand,import_max_demand_pv1,export_max_demand,export_max_demand_pv1,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	stmt.setString(1, readingModel.get(i).getSerial());
				stmt.setString(2, readingModel.get(i).getCustomerRef());
				stmt.setString(3, readingModel.get(i).getBranch());
				stmt.setString(4, readingModel.get(i).getDepot());
				stmt.setString(5, readingModel.get(i).getReqData().optString("0.9.2_0")+" "+readingModel.get(i).getReqData().optString("0.9.1_0"));//Datetime
				stmt.setString(6, readingModel.get(i).getReqData().optString("1.8.1_0"));//Import TR1
				stmt.setString(7, readingModel.get(i).getReqData().optString("1.8.2_0"));//Import TR2
				stmt.setString(8, readingModel.get(i).getReqData().optString("1.8.3_0"));//Import TR3
				stmt.setString(9, readingModel.get(i).getReqData().optString("1.8.0_0"));//Import Total
				stmt.setString(10, readingModel.get(i).getReqData().optString("1.8.1*01_0"));//Import TR1 PV1
				stmt.setString(11, readingModel.get(i).getReqData().optString("1.8.2*01_0"));//Import TR2 PV1
				stmt.setString(12, readingModel.get(i).getReqData().optString("1.8.3*01_0"));//Import TR3 PV1
				stmt.setString(13, readingModel.get(i).getReqData().optString("1.8.0*01_0"));//Import Total PV1
				stmt.setString(14, readingModel.get(i).getReqData().optString("2.8.1_0"));//Export TR1
				stmt.setString(15, readingModel.get(i).getReqData().optString("2.8.2_0"));//Export TR2
				stmt.setString(16, readingModel.get(i).getReqData().optString("2.8.3_0"));//Export TR3
				stmt.setString(17, readingModel.get(i).getReqData().optString("2.8.0_0"));//Export Total
				stmt.setString(18, readingModel.get(i).getReqData().optString("2.8.1*01_0"));//Export TR1 PV1
				stmt.setString(19, readingModel.get(i).getReqData().optString("2.8.2*01_0"));//Export TR2 PV1
				stmt.setString(20, readingModel.get(i).getReqData().optString("2.8.3*01_0"));//Export TR3 PV1
				stmt.setString(21, readingModel.get(i).getReqData().optString("2.8.0*01_0"));//Export Total PV1
				stmt.setString(22, readingModel.get(i).getReqData().optString("9.6.0_0"));//Import Max Demand
				stmt.setString(23, readingModel.get(i).getReqData().optString("9.6.0*01_0"));//Import Max Demand PV1
				stmt.setString(24, readingModel.get(i).getReqData().optString("10.6.0_0"));//Export Max Demand
				stmt.setString(25, readingModel.get(i).getReqData().optString("10.6.0*01_0"));//Export Max Demand PV1
				stmt.setString(26, readingModel.get(i).getReqData().optString("31.7.0_0"));//Phase A Current
				stmt.setString(27, readingModel.get(i).getReqData().optString("51.7.0_0"));//Phase B Current
				stmt.setString(28, readingModel.get(i).getReqData().optString("71.7.0_0"));//Phase C Current
				stmt.setString(29, readingModel.get(i).getReqData().optString("32.7.0_0"));//Phase A Voltage
				stmt.setString(30, readingModel.get(i).getReqData().optString("52.7.0_0"));//Phase B Voltage
				stmt.setString(31, readingModel.get(i).getReqData().optString("72.7.0_0"));//Phase C Voltage
            }
            @Override
            public int getBatchSize() {
                return readingModel.size();
            }
        });
	}
	
	
	//Insert billing readings
	@Transactional()
	public void insertBillingReadingRecords(List<AmiDataModel> readingModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO billing_reading."+yearMonth+" (serial,customer_ref,branch,csc,datetime,import_tr1,import_tr2,import_tr3,import_total,import_tr1_pv1,import_tr2_pv1,import_tr3_pv1,import_total_pv1,export_tr1,export_tr2,export_tr3,export_total,export_tr1_pv1,export_tr2_pv1,export_tr3_pv1,export_total_pv1,import_max_demand,import_max_demand_pv1,export_max_demand,export_max_demand_pv1,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	stmt.setString(1, readingModel.get(i).getSerial());
				stmt.setString(2, readingModel.get(i).getCustomerRef());
				stmt.setString(3, readingModel.get(i).getBranch());
				stmt.setString(4, readingModel.get(i).getDepot());
				stmt.setString(5, readingModel.get(i).getReqData().optString("0.9.2_0")+" "+readingModel.get(i).getReqData().optString("0.9.1_0"));//Datetime
				stmt.setString(6, readingModel.get(i).getReqData().optString("1.8.1_0"));//Import TR1
				stmt.setString(7, readingModel.get(i).getReqData().optString("1.8.2_0"));//Import TR2
				stmt.setString(8, readingModel.get(i).getReqData().optString("1.8.3_0"));//Import TR3
				stmt.setString(9, readingModel.get(i).getReqData().optString("1.8.0_0"));//Import Total
				stmt.setString(10, readingModel.get(i).getReqData().optString("1.8.1*01_0"));//Import TR1 PV1
				stmt.setString(11, readingModel.get(i).getReqData().optString("1.8.2*01_0"));//Import TR2 PV1
				stmt.setString(12, readingModel.get(i).getReqData().optString("1.8.3*01_0"));//Import TR3 PV1
				stmt.setString(13, readingModel.get(i).getReqData().optString("1.8.0*01_0"));//Import Total PV1
				stmt.setString(14, readingModel.get(i).getReqData().optString("2.8.1_0"));//Export TR1
				stmt.setString(15, readingModel.get(i).getReqData().optString("2.8.2_0"));//Export TR2
				stmt.setString(16, readingModel.get(i).getReqData().optString("2.8.3_0"));//Export TR3
				stmt.setString(17, readingModel.get(i).getReqData().optString("2.8.0_0"));//Export Total
				stmt.setString(18, readingModel.get(i).getReqData().optString("2.8.1*01_0"));//Export TR1 PV1
				stmt.setString(19, readingModel.get(i).getReqData().optString("2.8.2*01_0"));//Export TR2 PV1
				stmt.setString(20, readingModel.get(i).getReqData().optString("2.8.3*01_0"));//Export TR3 PV1
				stmt.setString(21, readingModel.get(i).getReqData().optString("2.8.0*01_0"));//Export Total PV1
				stmt.setString(22, readingModel.get(i).getReqData().optString("9.6.0_0"));//Import Max Demand
				stmt.setString(23, readingModel.get(i).getReqData().optString("9.6.0*01_0"));//Import Max Demand PV1
				stmt.setString(24, readingModel.get(i).getReqData().optString("10.6.0_0"));//Export Max Demand
				stmt.setString(25, readingModel.get(i).getReqData().optString("10.6.0*01_0"));//Export Max Demand PV1
				stmt.setString(26, readingModel.get(i).getReqData().optString("31.7.0_0"));//Phase A Current
				stmt.setString(27, readingModel.get(i).getReqData().optString("51.7.0_0"));//Phase B Current
				stmt.setString(28, readingModel.get(i).getReqData().optString("71.7.0_0"));//Phase C Current
				stmt.setString(29, readingModel.get(i).getReqData().optString("32.7.0_0"));//Phase A Voltage
				stmt.setString(30, readingModel.get(i).getReqData().optString("52.7.0_0"));//Phase B Voltage
				stmt.setString(31, readingModel.get(i).getReqData().optString("72.7.0_0"));//Phase C Voltage
            }
            @Override
            public int getBatchSize() {
                return readingModel.size();
            }
        });
	}
	
	//Insert meter status retrieval records
	@Transactional()
	public void insertMeterStatusRecords(List<AmiDataModel> statusModel,String yearMonth) {
		
		String sql = "INSERT IGNORE INTO meter_status."+yearMonth+" (serial,customer_ref,branch,csc,datetime,sec_switch_reg,bat_use_counter,in_bat_voltage,ex_bat_voltage,fraud_status,power_status,error_object,alarm_object) values (?,?,?,?,?,?,?,?,?,?,?,?,?)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
			@Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	stmt.setString(1, statusModel.get(i).getSerial());
				stmt.setString(2, statusModel.get(i).getCustomerRef());
				stmt.setString(3, statusModel.get(i).getBranch());
				stmt.setString(4, statusModel.get(i).getDepot());
				stmt.setString(5, statusModel.get(i).getReqData().optString("0.9.2_0")+" "+statusModel.get(i).getReqData().optString("0.9.1_0"));//Datetime
				stmt.setString(6, statusModel.get(i).getReqData().optString("96.2.4_0")); //Security switches register
				stmt.setString(7, statusModel.get(i).getReqData().optString("96.6.0_0"));//Battery use time counter (min)
				stmt.setString(8, statusModel.get(i).getReqData().optString("96.6.3_0"));//Int. Battery Voltage (V)
				stmt.setString(9, statusModel.get(i).getReqData().optString("96.6.3_1"));//Ext. Battery Voltage (V)
				stmt.setString(10, statusModel.get(i).getReqData().optString("96.10.5_0"));//Fraud status register
				stmt.setString(11, statusModel.get(i).getReqData().optString("96.10.8_0"));//Power status register
				stmt.setString(12, statusModel.get(i).getReqData().optString("97.97.0_0"));//Error object register
				stmt.setString(13, statusModel.get(i).getReqData().optString("97.98.0_0"));//Alarm object register
            }
            @Override
            public int getBatchSize() {
                return statusModel.size();
            }
        });
	}
	
	
	
	//Insert meter inventory records
	@Transactional()
	public void insertMeterInventoryRecords(List<AmiDataModel> profileModel) {
		
		//Avoid updating meter allocation req. id
		String sql = "INSERT INTO power_meter.meter (serial,req_id,customer_ref,branch,csc,category,node_type,substation_id,pole_id,subtype_id,ebill_status,export_status,imei,meter_status) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?) "+
                "ON DUPLICATE KEY UPDATE "
                + "customer_ref = VALUES(customer_ref),"
                + "branch = VALUES(branch),"
                + "csc = VALUES(csc),"
                + "category = VALUES(category),"
                + "node_type = VALUES(node_type),"
                + "substation_id = VALUES(substation_id),"
                + "pole_id = VALUES(pole_id),"
                + "subtype_id = VALUES(subtype_id),"
                + "ebill_status = VALUES(ebill_status),"
                + "export_status = VALUES(export_status),"
                + "meter_status = VALUES(meter_status),"
				+ "imei = VALUES(imei)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, profileModel.get(i).getSerial()); //Meter Serial
				stmt.setString(2, "");  //Meter req id
				stmt.setString(3, profileModel.get(i).getCustomerRef());  //Account No
				stmt.setString(4, profileModel.get(i).getBranch()); //Branch
				stmt.setString(5, profileModel.get(i).getDepot()); //CSC
				stmt.setString(6, profileModel.get(i).getCategory());//Account category
				stmt.setString(7, profileModel.get(i).getNodeType());//Node type
				stmt.setString(8, profileModel.get(i).getSubstationId());//Transformer code
				stmt.setString(9, profileModel.get(i).getPoleId());//Pole id
				stmt.setString(10, profileModel.get(i).getSubTypeId());//Sub type Id
				stmt.setString(11, profileModel.get(i).getHasEbilling());//Whether account has eblling
				stmt.setString(12, profileModel.get(i).getHasExport());//Whether account has exprt
				stmt.setString(13, profileModel.get(i).getReqData().getString("imei"));//Meter communication imei
				stmt.setString(14, profileModel.get(i).getStatus());//Meter communication status
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
	}
	
	
	//Update the request id in meter inventory table
	@Transactional()
	public void updateMeterRequestId (List<MeterReqIdUpdateModel> requestDataArray) {
		
		String sql = "UPDATE power_meter.meter SET req_id = ? WHERE serial = ?";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, requestDataArray.get(i).getMeterReqId());
				stmt.setString(2, requestDataArray.get(i).getSerial());
            }
            @Override
            public int getBatchSize() {
                return requestDataArray.size();
            }
        });
	}
	
	
	//Insert assigned meter records
	@Transactional()
	public void insertAssignedMeterInventoryRecords(List<AmiDataModel> profileModel,String yearMonth) {
		
		String sql = "INSERT INTO assigned_meters."+yearMonth+" (serial,date,branch,subtype_id,meter_status,prev_meter_status,updated_date) values (?,?,?,?,?,?,?)";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, profileModel.get(i).getSerial());//Meter Serial
				stmt.setString(2, profileModel.get(i).getReqData().optString("currentDate"));//Date
				stmt.setString(3, profileModel.get(i).getBranch());//Branch
				stmt.setString(4, profileModel.get(i).getSubTypeId());//Sub type Id
				stmt.setString(5, profileModel.get(i).getStatus());//Meter communication status
				stmt.setString(6, profileModel.get(i).getReqData().optString("prevStatus"));//Previous meter status
				stmt.setString(7, profileModel.get(i).getReqData().optString("statusUpdatedDateTime"));//Status updated time
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
	}
	
	//Update the previous meter status data for assigned state meters
	@Transactional()
	public void updateAssignedMeterStatusData (List<MeterStatusUpdateDataModel> requestDataArray,String yearMonth) {
		
		String sql = "UPDATE assigned_meters."+yearMonth+" SET prev_meter_status = ?, updated_date=? WHERE serial = ? and date= ?";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
    			stmt.setString(1, requestDataArray.get(i).getPrevMeterStatus());
				stmt.setString(2, requestDataArray.get(i).getUpdatedTime());
				stmt.setString(3, requestDataArray.get(i).getSerial());
				stmt.setString(4, requestDataArray.get(i).getCurrentTime());
            }
            
            @Override
            public int getBatchSize() {
                return requestDataArray.size();
            }
        });
	}
	
	
	//Insert communication module inventory data
	@Transactional()
	public void insertComInventoryRecords(List<AmiDataModel> inventoryModel) {
		
		String sql = "INSERT INTO power_meter.module (imei,branch,subtype_id,com_status) values (?,?,?,?) "+
				"ON DUPLICATE KEY UPDATE "
				+ "com_status = VALUES(com_status)";
				
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, inventoryModel.get(i).getSerial());//Imei no
				stmt.setString(2, inventoryModel.get(i).getBranch());//Branch
				stmt.setString(3, inventoryModel.get(i).getSubTypeId());//Sub type Id
				stmt.setString(4, inventoryModel.get(i).getStatus());//Communication module status
            }
            
            @Override
            public int getBatchSize() {
                return inventoryModel.size();
            }
        });
	}
	
	
	//Insert Meter allocation data
	@Transactional()
	public void insertMeterAllocationRecords(List<AmiDataModel> meterReqModel) {
		
		//Avoid updating meter allocation req. id
		String sql = "INSERT INTO requests.meter (req_id,branch,request_date,dispatch_date,req_status,req_count,accepted_count,req_remarks,req_purpose,node_type,sub_type_id,req_by,is_completed) values (?,?,?,?,?,?,?,?,?,?,?,?,?) "+
                "ON DUPLICATE KEY UPDATE "
                + "req_status = VALUES(req_status),"
                + "accepted_count = VALUES(accepted_count)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, meterReqModel.get(i).getSerial()); //Req Id
				stmt.setString(2, meterReqModel.get(i).getBranch()); //Branch
				stmt.setString(3, meterReqModel.get(i).getReqData().getString("requestDate"));//Request Date
				stmt.setString(4, "");//Dispatch Date
				stmt.setString(5, meterReqModel.get(i).getReqData().getString("requestStatus"));//Meter request Status
				stmt.setString(6, meterReqModel.get(i).getReqData().getString("requestedCount"));//Meter Request count
				stmt.setString(7, meterReqModel.get(i).getReqData().getString("acceptedCount"));//Accepted count by SDMC
				stmt.setString(8, meterReqModel.get(i).getReqData().getString("requestRemarks"));//Meter request remarks
				stmt.setString(9, meterReqModel.get(i).getReqData().getString("requestPurpose"));//Purpose of the request
				stmt.setString(10, meterReqModel.get(i).getNodeType());//Node type which meters will fall into
				stmt.setString(11, meterReqModel.get(i).getSubTypeId());//Get meter sub type id
				stmt.setString(12, meterReqModel.get(i).getReqData().getString("requestedBy"));//Meter requester
				stmt.setString(13, "FALSE");//Whether all details are available for request locally
				
            }
            @Override
            public int getBatchSize() {
                return meterReqModel.size();
            }
        });
	}
	
	
	//Update the status of meter allocation request when all the details are locally available
	@Transactional()
	public void updateStatusAllocationRecords(String reqId,String dispatchedDate) {
        String sql = "UPDATE requests.meter SET is_completed='TRUE', dispatch_date=? WHERE req_id=?";
        jdbcTemplate.update(sql, dispatchedDate,reqId);
    }
	
	
	
	//Insert communication module requests
	@Transactional()
	public void insertComAllocationRecords(List<AmiDataModel> meterReqModel) {
		
		//Avoid updating meter allocation req. id
		String sql = "INSERT INTO requests.module (req_id,branch,request_date,dispatch_date,req_status,req_count,accepted_count,req_remarks,sub_type_id,req_by) values (?,?,?,?,?,?,?,?,?,?) "+
                "ON DUPLICATE KEY UPDATE "
                + "req_status = VALUES(req_status), "
                + "accepted_count = VALUES(accepted_count)";
		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement stmt, int i) throws SQLException {
            	
    			stmt.setString(1, meterReqModel.get(i).getSerial());//Req Id
				stmt.setString(2, meterReqModel.get(i).getBranch());//Branch
				stmt.setString(3, meterReqModel.get(i).getReqData().getString("requestDate"));//Module Request Date
				stmt.setString(4, "");//Module dispatch Date
				stmt.setString(5, meterReqModel.get(i).getReqData().getString("requestStatus"));//Module request Status
				stmt.setString(6, meterReqModel.get(i).getReqData().getString("requestedCount"));//Module Request count
				stmt.setString(7, meterReqModel.get(i).getReqData().getString("acceptedCount"));//Accepted count by SDMC
				stmt.setString(8, meterReqModel.get(i).getReqData().getString("requestRemarks"));//Module request remarks
				stmt.setString(9, meterReqModel.get(i).getSubTypeId());//Communication module Sub type
				stmt.setString(10, meterReqModel.get(i).getReqData().getString("requestedBy"));//Module requester
            }
            @Override
            public int getBatchSize() {
                return meterReqModel.size();
            }
        });
	}
	
	//Insert operation details to db
	@Transactional()
	public void insertTransactionData(String operation, String datetime,String status) {
        String sql = "INSERT INTO power_meter.transactions (operation,datetime,status) VALUES (?,?,?)";
        jdbcTemplate.update(sql, operation, datetime, status);
    }
	
	
	
	//Insert cron job operations at startup if unavailable
	@Transactional()
	public void insertInitialCronData() {
		for (TransactionEnums operationCode : TransactionEnums.values()) {
			String sql = "INSERT IGNORE INTO power_meter.cron_jobs (operation,cron_expression) VALUES (?,?)";
		       jdbcTemplate.update(sql, String.valueOf(operationCode), "");
		}
	}
	
	
	//Insert dump data to db table
	@Transactional()
	public void insertLpDumpData(List<AmiDataModel> profileModel , String tableName) {

		LOG.info("Inserting data to {}",tableName);
		
		String sql = "INSERT IGNORE INTO load_profile."+tableName+" (serial,customer_ref,branch,csc,datetime,avg_import_kw,avg_export_kw,avg_import_kva,avg_export_kva,import_total,export_total,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) {
            	
            	try {
            		stmt.setString(1, profileModel.get(i).getSerial()); //Meter Serial
    				stmt.setString(2, profileModel.get(i).getCustomerRef());  //Account No
    				stmt.setString(3, profileModel.get(i).getBranch()); //Branch
    				stmt.setString(4, profileModel.get(i).getDepot()); //CSC
    				
    				JSONObject profileData = profileModel.get(i).getReqData(); //JSON request
    				
    				stmt.setString(5, profileData.optString("0.9.2_0") +" "+profileData.optString("0.9.1_0"));//Date Time
    				
    				stmt.setString(6, profileData.optString("LP_1.5.0"));//Avg. Import kW
    				stmt.setString(7, profileData.optString("LP_2.5.0"));//Avg. Export kW
    				stmt.setString(8, profileData.optString("LP_9.5.0"));//Avg. Import kVA
    				stmt.setString(9, profileData.optString("LP_10.5.0"));//Avg. Export kVA
    				stmt.setString(10, profileData.optString("LP_1.8.0"));//Total Import kWh (kWh)
    				stmt.setString(11, profileData.optString("LP_2.8.0"));//Total Export kWh (kWh)
    				
    				try {
    					stmt.setString(12, profileData.optString("LP_31.7.0"));//Phase A Inst. Current
    				}catch (Exception ex) {
    					stmt.setString(12, profileData.optString("LP_11.25.0"));//Phase A Avg Current
    				}
    				
    				stmt.setString(13, profileData.optString("LP_51.7.0"));//Phase B Inst. Current
    				stmt.setString(14, profileData.optString("LP_71.7.0"));//Phase C Inst. Current
    				
    				try {
    					stmt.setString(15, profileData.optString("LP_32.7.0"));//Phase A Avg Voltage
    				}catch (Exception ex) {
    					stmt.setString(15, profileData.optString("LP_12.25.0"));//Phase A Avg Voltage
    				}

    				stmt.setString(16, profileData.optString("LP_52.7.0"));//Phase B Inst. Voltage
    				stmt.setString(17, profileData.optString("LP_72.7.0"));//Phase C Inst. Voltage
    				
            	}catch (Exception ex) {
            		LOG.error("Error in Inserting data to {} as {}",tableName,ex);
            	}
            	
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
		
	}
	
	
	//Insert same LP data
	@Transactional()
	public void insertSameLpData(List<LPDataModel> profileModel) {

		LOG.info("Inserting data to load_profile.202506");
		
		String sql = "INSERT IGNORE INTO load_profile.202506 (serial,customer_ref,branch,csc,datetime,avg_import_kw,avg_export_kw,avg_import_kva,avg_export_kva,import_total,export_total,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) {
            	
            	try {
            		stmt.setString(1, profileModel.get(i).getSerial()); //Meter Serial
    				stmt.setString(2, profileModel.get(i).getCustomer_ref());  //Account No
    				stmt.setString(3, profileModel.get(i).getBranch()); //Branch
    				stmt.setString(4, profileModel.get(i).getCsc()); //CSC
    				
    				
    				stmt.setString(5, profileModel.get(i).getDatetime());//Date Time
    				
    				stmt.setString(6, profileModel.get(i).getAvg_import_kw());//Avg. Import kW
    				stmt.setString(7, profileModel.get(i).getAvg_export_kw());//Avg. Export kW
    				stmt.setString(8, profileModel.get(i).getAvg_import_kva());//Avg. Import kVA
    				stmt.setString(9, profileModel.get(i).getAvg_export_kva());//Avg. Export kVA
    				stmt.setString(10, profileModel.get(i).getImport_total());//Total Import kWh (kWh)
    				stmt.setString(11, profileModel.get(i).getExport_total());//Total Export kWh (kWh)
    				
    				stmt.setString(12, profileModel.get(i).getPhase_a_current());//Phase A Current
    				
    				stmt.setString(13, profileModel.get(i).getPhase_b_current());//Phase B Inst. Current
    				stmt.setString(14, profileModel.get(i).getPhase_c_current());//Phase C Inst. Current
    				
    				stmt.setString(15, profileModel.get(i).getPhase_a_voltage());//Phase A Voltage

    				stmt.setString(16, profileModel.get(i).getPhase_b_voltage());//Phase B Inst. Voltage
    				stmt.setString(17, profileModel.get(i).getPhase_c_voltage());//Phase C Inst. Voltage
    				
            	}catch (Exception ex) {
            		LOG.error("Error in Inserting data to load_profile.202506 as {}",ex);
            	}
            	
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
		
	}
	
	
	//For Mr.Udayantha
	@Transactional()
	public void insertSameLpDataSpecial(List<LPDataModel> profileModel) {

		LOG.info("Inserting data to analytics.substation_lp_norm");
		
		String sql = "INSERT IGNORE INTO analytics.substation_lp_norm (month_tag,substation_id,customer_ref,branch,csc,datetime,import_total,export_total,avg_import_kw,avg_export_kw,avg_import_kva,avg_export_kva,phase_a_current,phase_b_current,phase_c_current,phase_a_voltage,phase_b_voltage,phase_c_voltage) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) {
            	
            	try {
            		stmt.setString(1, "202510"); //Month tag
    				stmt.setString(2, profileModel.get(i).getTransformer_code());  
    				stmt.setString(3, profileModel.get(i).getCustomer_ref());  
    				stmt.setString(4, profileModel.get(i).getBranch()); //Branch
    				stmt.setString(5, profileModel.get(i).getCsc()); //CSC
    				
    				
    				stmt.setString(6, profileModel.get(i).getDatetime());//Date Time
    				
    				try {
    					stmt.setDouble(7, Double.valueOf(profileModel.get(i).getImport_total()));//Total Import kWh (kWh)
    				}catch (Exception ex){
    					stmt.setNull(7, Types.DOUBLE);
    				}
    				
    				try {
    					stmt.setDouble(8, Double.valueOf(profileModel.get(i).getExport_total()));//Total Export kWh (kWh)
    				}catch (Exception ex){
    					stmt.setNull(8, Types.DOUBLE);
    				}
    				
					try {
						stmt.setDouble(9, Double.valueOf(profileModel.get(i).getAvg_import_kw()));//Avg. Import kW
					}catch (Exception ex){
						stmt.setNull(9, Types.DOUBLE);
					}
    				
					try {
						stmt.setDouble(10, Double.valueOf(profileModel.get(i).getAvg_export_kw()));//Avg. Export kW
					}catch (Exception ex){
						stmt.setNull(10, Types.DOUBLE);
					}
					
					
					try {
						stmt.setDouble(11, Double.valueOf(profileModel.get(i).getAvg_import_kva()));//Avg. Import kVA
					}catch (Exception ex){
						stmt.setNull(11, Types.DOUBLE);
					}
    				
					try {
						stmt.setDouble(12, Double.valueOf(profileModel.get(i).getAvg_export_kva()));//Avg. Export kVA
					}catch (Exception ex){
						stmt.setNull(12, Types.DOUBLE);
					}
    				
					try {
						stmt.setDouble(13, Double.valueOf(profileModel.get(i).getPhase_a_current()));//Phase A Current
					}catch (Exception ex){
						stmt.setNull(13, Types.DOUBLE);
					}
					
					try {
						stmt.setDouble(14, Double.valueOf(profileModel.get(i).getPhase_b_current()));//Phase B Current
					}catch (Exception ex){
						stmt.setNull(14, Types.DOUBLE);
					}
					
					try {
						stmt.setDouble(15, Double.valueOf(profileModel.get(i).getPhase_c_current()));//Phase C Current
					}catch (Exception ex){
						stmt.setNull(15, Types.DOUBLE);
					}
    				
    				
					try {
						stmt.setDouble(16, Double.valueOf(profileModel.get(i).getPhase_a_voltage()));//Phase A Voltage
					}catch (Exception ex){
						stmt.setNull(16, Types.DOUBLE);
					}
					
					try {
						stmt.setDouble(17, Double.valueOf(profileModel.get(i).getPhase_b_voltage()));//Phase B Voltage
					}catch (Exception ex){
						stmt.setNull(17, Types.DOUBLE);
					}
					
					try {
						stmt.setDouble(18, Double.valueOf(profileModel.get(i).getPhase_c_voltage()));//Phase C Voltage
					}catch (Exception ex){
						stmt.setNull(18, Types.DOUBLE);
					}
    				
            	}catch (Exception ex) {
            		LOG.error("Error in Inserting data to analytics.substation_lp_norm as {}",ex);
            	}
            	
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
		
	}
	
	
	
	
	@Transactional()
	public void insertSameNmdLpData(List<NmdLPDataModel> profileModel) {

		LOG.info("Inserting data to nmd_profile.202508");
		
		String sql = "INSERT IGNORE INTO nmd_profile.202508 (serial,customer_ref,category,obis,substation_id,datetime,branch,csc,phase_a_voltage,phase_b_voltage, phase_c_voltage,no_of_interruptions_occurred,no_of_sags_occurred,no_of_swells_occurred, maximum_voltage_occurred,minimum_voltage_occurred,faulty_phases,disturbance_type,duration_of_disturbance,va_during_disturbance,vb_during_disturbance,vc_during_disturbance) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
           
			@Override
            public void setValues(PreparedStatement stmt, int i) {
            	
            	try {
            		stmt.setString(1, profileModel.get(i).getSerial()); //Meter Serial
    				stmt.setString(2, profileModel.get(i).getCustomer_ref());  //Account No
    				stmt.setString(3, profileModel.get(i).getCategory()); 
    				stmt.setString(4, profileModel.get(i).getObis()); 
    				
    				stmt.setString(5, profileModel.get(i).getSubstation_id());
    				
    				stmt.setString(6, profileModel.get(i).getDatetime());
    				stmt.setString(7, profileModel.get(i).getBranch());
    				stmt.setString(8, profileModel.get(i).getCsc());
    				stmt.setString(9, profileModel.get(i).getPhase_a_voltage());
    				stmt.setString(10, profileModel.get(i).getPhase_b_voltage());
    				stmt.setString(11, profileModel.get(i).getPhase_c_voltage());
    				
    				stmt.setString(12, profileModel.get(i).getNo_of_interruptions_occurred());
    				stmt.setString(13, profileModel.get(i).getNo_of_sags_occurred());
    				stmt.setString(14, profileModel.get(i).getNo_of_swells_occurred());
    				
    				stmt.setString(15, profileModel.get(i).getMaximum_voltage_occurred());
    				stmt.setString(16, profileModel.get(i).getMinimum_voltage_occurred());
    				
    				stmt.setString(17, profileModel.get(i).getFaulty_phases());
    				stmt.setString(18, profileModel.get(i).getDisturbance_type());
    				stmt.setString(19, profileModel.get(i).getDuration_of_disturbance());
    				
    				stmt.setString(20, profileModel.get(i).getVa_during_disturbance());
    				stmt.setString(21, profileModel.get(i).getVb_during_disturbance());
    				stmt.setString(22, profileModel.get(i).getVc_during_disturbance());
    				
            	}catch (Exception ex) {
            		LOG.error("Error in Inserting data to nmd_profile.202508 as {}",ex);
            	}
            	
            }
            @Override
            public int getBatchSize() {
                return profileModel.size();
            }
        });
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	


	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}