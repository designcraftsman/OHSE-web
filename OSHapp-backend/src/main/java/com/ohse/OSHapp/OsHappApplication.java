package com.ohse.OSHapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class OsHappApplication {

	public static void main(String[] args) {
		SpringApplication.run(OsHappApplication.class, args);
	}

}
