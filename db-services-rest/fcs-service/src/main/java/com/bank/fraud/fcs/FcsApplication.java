package com.bank.fraud.fcs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Fraud Check System main application class.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.bank.fraud"})
public class FcsApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FcsApplication.class, args);
    }
} 