package com.example.saurav;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


/**
 * Main entry point for client-service.
 * @EnableFeignClients activates Feign interface scanning and creates runtime clients.
 **/
@SpringBootApplication
@EnableFeignClients
public class EmployeeServiceFeignClientApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmployeeServiceFeignClientApplication.class, args);
	}

}
