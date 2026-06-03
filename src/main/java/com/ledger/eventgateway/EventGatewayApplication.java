package com.ledger.eventgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.ledger.eventgateway.client")
public class EventGatewayApplication {
	public static void main(String[] args) {
		SpringApplication.run(EventGatewayApplication.class, args);
	}
}
