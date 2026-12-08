package com.example.quakes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QuakesApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuakesApplication.class, args);
	}

}
