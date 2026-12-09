package com.learning.rest.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.learning.rest")
@EntityScan(basePackages = "com.learning.rest.domain")
@EnableJpaRepositories(basePackages = "com.learning.rest.impl.repo")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}