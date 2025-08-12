package com.bank.fraud.pps.controller;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.pps.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for payment processing operations.
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * Process a payment with fraud check.
     * 
     * @param payment the payment to process
     * @return payment processing result
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processPayment(@Valid @RequestBody Payment payment) {
        logger.info("Received payment processing request for transaction: {}", payment.getTransactionId());
        
        try {
            FraudCheckResult result = paymentService.processPayment(payment);
            
            Map<String, Object> response = Map.of(
                "transactionId", payment.getTransactionId(),
                "status", result.isApproved() ? "APPROVED" : "REJECTED",
                "message", result.getMessage(),
                "fraudCheckResult", result
            );
            
            logger.info("Payment processing completed for transaction: {} - Status: {}", 
                       payment.getTransactionId(), response.get("status"));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing payment for transaction: {}", payment.getTransactionId(), e);
            
            Map<String, Object> errorResponse = Map.of(
                "transactionId", payment.getTransactionId(),
                "status", "ERROR",
                "message", "Payment processing failed: " + e.getMessage()
            );
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "Payment Processing System"));
    }
} 