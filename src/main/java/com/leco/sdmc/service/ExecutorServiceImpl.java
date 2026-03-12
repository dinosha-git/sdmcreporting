package com.leco.sdmc.service;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.leco.sdmc.DayBillingModel.DailyBillingResponseDto;

@Service
@Component
public class ExecutorServiceImpl {
	static final Logger logger = LoggerFactory.getLogger(ExecutorServiceImpl.class);

	ExecutorService executorService;
	
	@Autowired
	private DbService dbService;
	
	private final int POOL_SIZE = 8;
	private final String THREAD_NAME = "API_THREAD-";
	
	
	//Define threads
	ThreadFactory customThreadFactory = new ThreadFactory() {
        private int count = 1;

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName(THREAD_NAME + count++);
            thread.setDaemon(false); 
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.setUncaughtExceptionHandler((t, e) -> 
            logger.error("Uncaught exception in thread " + t.getName() + ": " + e.getMessage()));
            return thread;
        }
    };
	
    public ExecutorServiceImpl() {
		executorService = Executors.newFixedThreadPool(POOL_SIZE, customThreadFactory);
	}
    
    
	public ExecutorService getExecutorService() {
		return executorService;
	}
	public void setExecutorService(ExecutorService executorService) {
		this.executorService = executorService;
	}


	public  DailyBillingResponseDto getDayBillingRecords(String accountNo,Map<String,String> requestParams) throws InterruptedException, ExecutionException{
		return executorService.submit(() -> dbService.fetchDayBillingRecords(accountNo,requestParams)).get();
	}
	
	public  DailyBillingResponseDto getDayBillingRecordsV1(String accountNo,Map<String,String> requestParams) throws InterruptedException, ExecutionException{
		return executorService.submit(() -> dbService.fetchDayBillingRecordsV1(accountNo,requestParams)).get();
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
}