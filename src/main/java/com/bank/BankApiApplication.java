package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BankApiApplication — Spring Boot entry point.
 * Run this class to start the embedded Tomcat server on port 8080.
 */
@SpringBootApplication
public class BankApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankApiApplication.class, args);
    }
}
