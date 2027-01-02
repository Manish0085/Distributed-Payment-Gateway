package com.razorpay.api_gateway_service;

import com.razorpay.api_gateway_service.security.SecurityRouteProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

import java.util.Arrays;

@SpringBootApplication
@EnableFeignClients
@EnableConfigurationProperties(SecurityRouteProperties.class)
@EnableDiscoveryClient
public class ApiGatewayServiceApplication {


	public static void main(String[] args) {
        
        SpringApplication.run(ApiGatewayServiceApplication.class, args);
	}

}
