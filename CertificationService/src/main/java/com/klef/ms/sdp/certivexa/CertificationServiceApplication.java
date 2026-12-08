package com.klef.ms.sdp.certivexa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableFeignClients
@EnableMethodSecurity
public class CertificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CertificationServiceApplication.class, args);
		System.out.println("Certification Service is Running...");
	}

}
