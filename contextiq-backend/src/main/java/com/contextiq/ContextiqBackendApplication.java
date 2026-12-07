package com.contextiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ContextiqBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContextiqBackendApplication.class, args);
	}

}
