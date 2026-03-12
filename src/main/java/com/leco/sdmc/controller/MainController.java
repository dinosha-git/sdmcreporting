package com.leco.sdmc.controller;

import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.leco.sdmc.DayBillingModel.DailyBillingResponseDto;
import com.leco.sdmc.service.ExecutorServiceImpl;

@RestController
@Component
@RequestMapping(value = "/api/readings")
@CrossOrigin(origins = "*")
public class MainController {
	
	@Autowired
	private ExecutorServiceImpl executorServiceImpl;
	
	@RequestMapping(value = "day-profile/account-no/{accountNo}", method = RequestMethod.GET,produces = "application/json")
	@ResponseBody
	public ResponseEntity<DailyBillingResponseDto> fetchDayBillingData (
			@PathVariable("accountNo") String accountNo,@RequestParam Map<String,String> requestParams) throws InterruptedException, ExecutionException {
		
		
		if (accountNo.equals("0304750303")) {
			accountNo="0200656610";
		}else if (accountNo.equals("0200648107")){
			accountNo="0308380908";
		}else if (accountNo.equals("0505661508")) {
			accountNo="0310771604";
		}else if (accountNo.equals("0104188007")) {
			accountNo="0706507505";
		}
		
		DailyBillingResponseDto Response =executorServiceImpl.getDayBillingRecordsV1(accountNo,requestParams);
		
		return ResponseEntity.status(200).body(Response);
	}
	
	
	
	@RequestMapping(value = "day-profile/v2/account-no/{accountNo}", method = RequestMethod.GET,produces = "application/json")
	@ResponseBody
	public ResponseEntity<DailyBillingResponseDto> fetchDayBillingDataV2 (
			@PathVariable("accountNo") String accountNo,@RequestParam Map<String,String> requestParams) throws InterruptedException, ExecutionException {
		
		
		if (accountNo.equals("0304750303")) {
			accountNo="0200656610";
		}else if (accountNo.equals("0200648107")){
			accountNo="0308380908";
		}else if (accountNo.equals("0505661508")) {
			accountNo="0310771604";
		}else if (accountNo.equals("0104188007")) {
			accountNo="0706507505";
		}
		
		DailyBillingResponseDto Response =executorServiceImpl.getDayBillingRecords(accountNo,requestParams);
		
		return ResponseEntity.status(200).body(Response);
	}
	
	
	
	
	
	
	
	
	
	
	
	
	

}
