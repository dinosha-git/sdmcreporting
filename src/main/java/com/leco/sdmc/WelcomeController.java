package com.leco.sdmc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class WelcomeController {
	private static final Logger LOG = LoggerFactory.getLogger(WelcomeController.class);

	@GetMapping("/")
	public String userloging() {
		LOG.info("routing welcome page");
		return "SDMC Reporting Application V1.0" ; 
	}
}