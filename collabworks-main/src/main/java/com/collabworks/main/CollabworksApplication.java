package com.collabworks.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.collabworks")
@EnableJpaRepositories(basePackages = "com.collabworks.service.repository")
@EntityScan(basePackages = "com.collabworks.api.entity")
public class CollabworksApplication {

	public static void main(String[] args) {
		SpringApplication.run(CollabworksApplication.class, args);
	}
}