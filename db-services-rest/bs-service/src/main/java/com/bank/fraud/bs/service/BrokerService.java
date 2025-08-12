package com.bank.fraud.bs.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Service for broker system operations.
 * Handles payment processing and communicates with FCS via internal messaging (JMS + XML).
 */
@Service
public class BrokerService {
    
    private static final Logger logger = LoggerFactory.getLogger(BrokerService.class);
    
    private final ProducerTemplate producerTemplate;
    
    // Map to store pending requests for correlation
    private final ConcurrentHashMap<String, CompletableFuture<FraudCheckResult>> pendingRequests = new ConcurrentHashMap<>();
    
    @Value("${bs.fcs.output.queue:jms:queue:bs.fcs.queue}")
    private String fcsOutputQueue;
    
    @Value("${bs.fcs.input.queue:jms:queue:fcs.bs.queue}")
    private String fcsInputQueue;
    
    @Autowired
    public BrokerService(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }
    
    /**
     * Process a payment with fraud check.
     * 
     * @param payment the payment to process
     * @return fraud check result
     */
    public FraudCheckResult processPayment(Payment payment) {
        logger.info("Processing payment for transaction: {}", payment.getTransactionId());
        
        try {
            // Step 1: Create a future to wait for the response
            CompletableFuture<FraudCheckResult> future = new CompletableFuture<>();
            pendingRequests.put(payment.getTransactionId(), future);
            
            // Step 2: Send payment to FCS via internal messaging (XML)
            logger.info("Sending payment to FCS via internal messaging: {}", payment.getTransactionId());
            producerTemplate.sendBody(fcsOutputQueue, payment);
            
            // Step 3: Wait for fraud check response
            logger.info("Waiting for fraud check response: {}", payment.getTransactionId());
            FraudCheckResult result = future.get(30, TimeUnit.SECONDS);
            
            // Step 4: Process the result
            if (result.isApproved()) {
                logger.info("Payment approved for transaction: {}", payment.getTransactionId());
            } else {
                logger.warn("Payment rejected for transaction: {} - Reason: {}", 
                           payment.getTransactionId(), result.getReason());
            }
            
            return result;
            
        } catch (Exception e) {
            pendingRequests.remove(payment.getTransactionId());
            logger.error("Error processing payment for transaction: {}", payment.getTransactionId(), e);
            throw new RuntimeException("Failed to process payment", e);
        } finally {
            pendingRequests.remove(payment.getTransactionId());
        }
    }
    
    /**
     * Handle fraud check response from FCS.
     * This method is called by the Camel route when a response is received.
     * 
     * @param result the fraud check result
     */
    public void handleFraudCheckResponse(FraudCheckResult result) {
        logger.info("Received fraud check response for transaction: {}", result.getTransactionId());
        
        CompletableFuture<FraudCheckResult> future = pendingRequests.get(result.getTransactionId());
        if (future != null) {
            future.complete(result);
        } else {
            logger.warn("No pending request found for transaction: {}", result.getTransactionId());
        }
    }
} 