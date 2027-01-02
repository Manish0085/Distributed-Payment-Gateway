package com.razorpay.payment_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {
		"com.razorpay.payment_service.entity",
		"com.razorpay.common_lib.entity"
})
@EnableJpaRepositories(basePackages = {
		"com.razorpay.payment_service.repository"
})
@EnableFeignClients(basePackages = {
		"com.razorpay.payment_service"
})
public class PaymentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentServiceApplication.class, args);
	}
}