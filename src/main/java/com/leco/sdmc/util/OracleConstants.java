package com.leco.sdmc.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class OracleConstants {
	
	
	//Oracle Database logins for reading insert
	public static final String readingInsertDbURL = "jdbc:oracle:thin:@10.20.0.32:1521:lecouat";
	public static final String readingInsertDbUsername = "ENTUSER";
	public static final String readingInsertDbPassword = "Leco123";	
	public static final String driver = "oracle.jdbc.OracleDriver";
	
	
	//......................................Oracle SQL queries to get data........................................//
    
    
    //Round down reading value
    public static double round(double value, int places) {
	    if (places < 0) throw new IllegalArgumentException();
	    BigDecimal bd = BigDecimal.valueOf(value);
	    bd = bd.setScale(places, RoundingMode.DOWN);
	    return bd.doubleValue();
	}
    
    
    
    
    
}