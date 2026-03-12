package com.leco.sdmc.util;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class AMIConstants {

	public static final String amiURL = "https://gw.smartgrid.cloud.leco.lk:443";
	
	//Original
	public static final String refresh_token = "e7adb4c9-421c-3160-89df-480f69ffdf02";
	public static final String client_id = "t5fr4haM1WtLhhavnfTk4szfKYEa";
	public static final String client_secret = "opi3LJlQUwVnaFXfp9tYxHCPzsAa";

	//test
	//public static final String refresh_token = "e3be9ca1-84a6-3bea-bb54-07f9c7b977c2";
	//public static final String client_id = "Q3D_VhoQX3yN2zD03FbqZQN4tMAa";
	//public static final String client_secret = "SEiuA8m22C4ZMDObLXEJG0gya8Ma";


	public static final List<String> branch_codes = Arrays.asList("00","01","02","03","04","05","06","07");
	public static final List<String> branch_names = Arrays.asList("HEADOFFICE","KOTTE","KELANIYA","MORATUWA","GALLE","KALUTARA","NEGOMBO","NUGEGODA");
	public static final List<String> csc_codes = Arrays.asList("00_1","01_1","01_3","01_6","02_1","02_2","02_3","02_4","03_1","03_2","03_3","03_4","04_1","04_2","04_3","05_1","05_2","05_3","06_1","06_2","06_3","07_1","07_2","07_3");
	public static final List<String> csc_names = Arrays.asList("TEST LAB","PITA-KOTTE","KOLONNAWA","KOTIKAWATTA","DALUGAMA","MAHARA","WATTALA","KANDANA","MORATUWA NORTH C.S.C","MORATUWA SOUTH C.S.C","KESELWATTA C.S.C","PANADURA C.S.C","GALLE","HIKKADUWA","AMBALANGODA","KALUTHARA","PAYAGALA","ALUTHGAMA","NEGOMBO","SEEDUWA","JA-ELA","NUGEGODA","BORALASGAMUWA","MAHARAGAMA");
	
	
	public static final List<String> sub_type_id = Arrays.asList("1","2","3","4","5","6","7","8");
	public static final List<String> sub_type = Arrays.asList("Single phase DLMS","Bulk DLMS","Three phase DLMS","Single phase IEC","Bulk IEC","Three phase IEC","NMD","ISKRA");

	public static final  String currentYearMonth =String.valueOf(Calendar.getInstance().get(Calendar.YEAR))+(Calendar.getInstance().get(Calendar.MONTH)+1 < 10 ? "0" : "") + String.valueOf(Calendar.getInstance().get(Calendar.MONTH)+1);
	
	
	public static final List<String> inactive_meter_request_states = Arrays.asList("CANCELLED","REJECTED_1","REJECTED_2");
}




