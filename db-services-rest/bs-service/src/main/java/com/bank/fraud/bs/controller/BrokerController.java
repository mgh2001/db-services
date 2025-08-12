package com.bank.fraud.bs.controller;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.bs.service.BrokerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for broker system operations.
 * Handles payment processing requests from PPS via REST API.
 * Uses internal messaging to communicate with FCS.
 */
@RestController
@RequestMapping("/api/v1/broker")
public class BrokerController {
    
    private static final Logger logger = LoggerFactory.getLogger(BrokerController.class);
    
    private final BrokerService brokerService;
    
    @Autowired
    public BrokerController(BrokerService brokerService) {
        this.brokerService = brokerService;
    }
    
    /**
     * Process a payment with fraud check.
     * 
     * @param payment the payment to process
     * @return fraud check result
     */
    @PostMapping("/process-payment")
    public ResponseEntity<FraudCheckResult> processPayment(@Valid @RequestBody Payment payment) {
        logger.info("Received payment processing request from PPS for transaction: {}", payment.getTransactionId());
        
        try {
            FraudCheckResult result = brokerService.processPayment(payment);
            
            logger.info("Payment processing completed for transaction: {} - Approved: {}", 
                       payment.getTransactionId(), result.isApproved());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error processing payment for transaction: {}", payment.getTransactionId(), e);
            
            FraudCheckResult errorResult = new FraudCheckResult();
            errorResult.setTransactionId(payment.getTransactionId());
            errorResult.setApproved(false);
            errorResult.setReason("Payment processing failed: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "Broker System"));
    }
} 