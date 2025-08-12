package com.bank.fraud.bs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Broker System main application class.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.bank.fraud"})
public class BsApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BsApplication.class, args);
    }
} 