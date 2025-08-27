package com.contentforge.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.beans.factory.annotation.Value;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
@EnableScheduling
public class BackendApplication {

    @Value("${DB_URL}")
    private String dbUrl;   // must be non-static to allow injection

    @PostConstruct
    public void print() {  // non-static method needed for @PostConstruct
        System.out.println("DB URL: " + dbUrl);
    }

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
