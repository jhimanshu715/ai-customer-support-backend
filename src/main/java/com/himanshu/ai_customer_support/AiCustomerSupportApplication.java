package com.himanshu.ai_customer_support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AiCustomerSupportApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiCustomerSupportApplication.class, args);
	}
}
