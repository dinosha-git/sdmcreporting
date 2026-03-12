package com.leco.sdmc;

import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@SpringBootApplication
@EnableScheduling
public class SdmCreportingApplication {

	
	public static void main(String[] args) throws IOException {
		SpringApplication.run(SdmCreportingApplication.class, args);
	}
	
	@Configuration
	public class ScheduledTaskConfig {

	    @Bean
	    public ThreadPoolTaskScheduler taskScheduler (){
	        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
	        taskScheduler.setPoolSize(5);
	        return taskScheduler;
	    }
	}
	
	/*
	@ControllerAdvice
	public class Handler {
		

	    @ExceptionHandler(Exception.class)
	    public ResponseEntity<Object> handle(Exception ex, 
	                HttpServletRequest request, HttpServletResponse response) {
	        if (ex instanceof NullPointerException) {
	            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	        }
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	    }
	}
*/

}
