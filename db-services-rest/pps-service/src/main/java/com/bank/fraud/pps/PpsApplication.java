package com.bank.fraud.pps;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Payment Processing System main application class.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.bank.fraud"})
public class PpsApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PpsApplication.class, args);
    }
} 