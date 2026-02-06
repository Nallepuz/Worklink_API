package com.work.WorkLink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
public class WorkLinkApplication {
	public static void main(String[] args) {
		SpringApplication.run(WorkLinkApplication.class, args);
	}
}

