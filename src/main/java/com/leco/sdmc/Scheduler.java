package com.leco.sdmc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import com.leco.sdmc.model.CronJobDefinitionModel;
import com.leco.sdmc.model.HistoricalReadingsEnums;
import com.leco.sdmc.model.ReadingProfileTypeEnums;
import com.leco.sdmc.model.TransactionEnums;
import com.leco.sdmc.service.DbService;
import com.leco.sdmc.service.MainService;

@Configuration
@EnableScheduling
@EnableAsync
public class Scheduler implements SchedulingConfigurer {
	
	private static final Logger LOG = LoggerFactory.getLogger(Scheduler.class);
	
	private final MainService mainService;
	private final DbService dbService;
	
	ExecutorService executorService;
	
	private final int POOL_SIZE = 2;
	private final String THREAD_NAME = "SYNC_THREAD-";

	//Define thread details
	ThreadFactory customThreadFactory = new ThreadFactory() {
        private int count = 1;

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName(THREAD_NAME + count++);
            thread.setDaemon(false); 
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.setUncaughtExceptionHandler((t, e) -> 
            LOG.error("Uncaught exception in thread " + t.getName() + ": " + e.getMessage()));
            return thread;
        }
    };
    
	@Autowired
	public Scheduler(MainService mainService,
			DbService dbService) {
		this.mainService = mainService;
		this.dbService = dbService;
		executorService = Executors.newScheduledThreadPool(POOL_SIZE, customThreadFactory);
	}
	
	
	//Get the cron expressions from db
	public List<CronJobDefinitionModel> getCronJobDefinitions() {
    	
        List<CronJobDefinitionModel> jobs = new ArrayList<>();
        
        for (TransactionEnums operationCoding : TransactionEnums.values()) {
        	
        	String cron = dbService.geCronExpressions(String.valueOf(operationCoding));
        	
        	//Filter out empty crons
        	if (!cron.equals("")) {
        		
            	List<String> cronExpressionArray = new ArrayList<>();
            	if (cron.contains("|")) {
            		String[] cronExpression = cron.split("\\|");
            		cronExpressionArray = new ArrayList<>(Arrays.asList(cronExpression));
            	}else {
            		cronExpressionArray.add(cron);
            	}
            	        	
            	for (int i=0;i<cronExpressionArray.size();i++){  
            		CronJobDefinitionModel dataModel = new CronJobDefinitionModel();
            		
            		switch (operationCoding) {
    				case DAILY_READING_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> dailyReadingDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case PROFILE_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> loadProfileDataSync());
    					jobs.add(dataModel);
    					break;	
    					
    				case ONLY_FIRST_READING_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> onlyFirstReadingDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case DAY_BILLING_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> dayBillingDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case NMD_LP_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> nmdProfileDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case METER_INVENTORY_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> meterInventoryDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case COM_INVENTORY_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> comInventoryDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case METER_REQUEST_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> meterInventoryDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case COM_REQUEST_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> comRequestDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case EVALUATION_REPORT_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> createEvaluationReport());
    					jobs.add(dataModel);
    					break;
    					
    				case METER_STATUS_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
    					dataModel.setTask(() -> meterStatusDataSync());
    					jobs.add(dataModel);
    					break;
    					
    				case DUMP_SYNC:
    					dataModel.setCronExpression(cronExpressionArray.get(i));
						dataModel.setTask(() -> dumpSync());
						jobs.add(dataModel);
						break;
    				}
            	}
        	}

        }
        return jobs;
    }
    
    

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
    	
    	List<CronJobDefinitionModel> cronJobs = getCronJobDefinitions();
    	
    	for (CronJobDefinitionModel job : cronJobs) {
    		taskRegistrar.addCronTask(
    				job.getTask(),
    				job.getCronExpression());
        }
        
    }
    

	//Meter evaluation report
	public void createEvaluationReport() {
		executorService.submit(()->mainService.createEvalReport());
	}
	
	//Day billing data sync
	public void dayBillingDataSync() {
		executorService.submit(()->mainService.downloadReadingProfiles(ReadingProfileTypeEnums.DBE));
	}
	
	//Only first readng sync
	public void onlyFirstReadingDataSync() {
		executorService.submit(()->mainService.downloadHistoricalReading(HistoricalReadingsEnums.ONLYFIRST));
	}

	//Daily reading sync
	public void dailyReadingDataSync() {
		executorService.submit(()->mainService.downloadHistoricalReading(HistoricalReadingsEnums.BILLING_REGISTERS_RETRIEVE));
	}
	
	//LP data sync
	public void loadProfileDataSync() {
		executorService.submit(()->mainService.downloadReadingProfiles(ReadingProfileTypeEnums.LP));
	}
	
	//Nmd profile data sync
	public void nmdProfileDataSync() {
		executorService.submit(()->mainService.downloadReadingProfiles(ReadingProfileTypeEnums.NLP));
	}
	
	//Meter inventory data sync
	public void meterInventoryDataSync() {
		executorService.submit(()->mainService.downloadMeterInventory());
	}
	
	//Com inventory data sync
	public void comInventoryDataSync() {
		executorService.submit(()->mainService.downloadComInventory());
	}
	
	//Download com requests
	public void comRequestDataSync() {
		executorService.submit(()->mainService.downloadComRequests());
	}

	//Meter status sync
	public void meterStatusDataSync() {
		executorService.submit(()->mainService.downloadHistoricalReading(HistoricalReadingsEnums.STATUS_RETRIEVE));
	}
	
	
	
	
	//Additional dump sync
	//Meter status sync
	//@EventListener(ContextRefreshedEvent.class)
	public void dumpSync() {
		executorService.submit(()->mainService.syncFromDump());
	}
	
	//@Scheduled(cron = "0 00 17 ? * *")
	//@EventListener(ContextRefreshedEvent.class)
	//public void sameSync() {
		//executorService.submit(()->mainService.syncFromSameNmdLPData());
	//}
	
	
	
}
