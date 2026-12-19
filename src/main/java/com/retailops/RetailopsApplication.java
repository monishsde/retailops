package com.retailops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RetailopsApplication {

	public static void main(String[] args) {
		SpringApplication.run(RetailopsApplication.class, args);
	}

}
