package com.mycompany.partnerorganizationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Users authenticate via JWT only; no default in-memory user/generated password.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PartnerOrganizationServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(PartnerOrganizationServiceApplication.class, args);
	}
}
