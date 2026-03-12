package com.leco.sdmc.repository;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

import com.leco.sdmc.DayBillingModel.OracleAccountDataModel;

@Repository
public class JdbcRepository2 {
	
	private final JdbcTemplate db2JdbcTemplate;
	
	@Autowired
	public JdbcRepository2(@Qualifier("db2JdbcTemplate") JdbcTemplate db2JdbcTemplate) {
		this.db2JdbcTemplate = db2JdbcTemplate;
	}
	
	//Get account information from UBS
	public OracleAccountDataModel getUbsAccountInfo(String accountNo,String branchCode) {
		
		String sql = "SELECT C1.ACCOUNT_NO,(SELECT b.METER_ID FROM NLECO.MST205 b WHERE b.STATUS='A' AND b.ACCOUNT_NO=C1.ACCOUNT_NO) AS METER_ID,BULK,(SELECT b.METER_ID FROM NLECO.MST205_GEN b WHERE b.STATUS='A' AND b.ACCOUNT_NO=C1.ACCOUNT_NO) AS GEN_METER_ID FROM "+branchCode+".CN001 C1 WHERE C1.ACCOUNT_NO='"+accountNo+"'";

		OracleAccountDataModel dataModel = new OracleAccountDataModel();
		db2JdbcTemplate.query(sql, new RowCallbackHandler() {
    	    public void processRow(ResultSet resultSet) throws SQLException {
    	        do {
    	        	
	            	dataModel.setAccountNo(resultSet.getString("ACCOUNT_NO").trim());
	            	dataModel.setMeterId(resultSet.getString("METER_ID").replace("LECO", "").trim());
	            	
	            	if (resultSet.getString("GEN_METER_ID")!=null) {
	            		dataModel.setGenMeterId(resultSet.getString("GEN_METER_ID").replace("LECO", "").trim());
	            	}else {
	            		dataModel.setGenMeterId("");
	            	}
	            	
	            	if (resultSet.getString("BULK").equals("Y")) {
	            		dataModel.setBulk(true);
	            	}
	            	dataModel.setSuccess(true);
	            	
    	        } while (resultSet.next());
    	    }
    	});
		return dataModel;
    }

}
