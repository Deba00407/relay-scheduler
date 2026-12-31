package com.debanjan.personal_projects.relay_scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Arrays;

@SpringBootApplication
@EnableScheduling
public class RelaySchedulerApplication {

	static void main(String[] args) {
		SpringApplication.run(RelaySchedulerApplication.class, args);
	}
}
