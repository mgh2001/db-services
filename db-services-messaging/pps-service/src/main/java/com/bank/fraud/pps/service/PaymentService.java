package com.bank.fraud.pps.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Currency;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Service for payment processing and fraud check integration.
 */
@Service
public class PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final ProducerTemplate producerTemplate;
    private final ObjectMapper objectMapper;
    
    // Map to store pending requests
    private final ConcurrentHashMap<String, CompletableFuture<FraudCheckResult>> pendingRequests = new ConcurrentHashMap<>();
    
    @Value("${pps.broker.endpoint:jms:queue:pps.bs.queue}")
    private String brokerEndpoint;
    
    @Value("${pps.broker.response.endpoint:jms:queue:bs.pps.queue}")
    private String brokerResponseEndpoint;
    
    @Autowired
    public PaymentService(ProducerTemplate producerTemplate, ObjectMapper objectMapper) {
        this.producerTemplate = producerTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Process a payment with validation and fraud check.
     * 
     * @param payment the payment to process
     * @return fraud check result
     */
    public FraudCheckResult processPayment(Payment payment) {
        logger.info("Processing payment for transaction: {}", payment.getTransactionId());
        
        // Step 1: Basic validation
        validatePayment(payment);
        
        // Step 2: Create a future to wait for the response
        CompletableFuture<FraudCheckResult> future = new CompletableFuture<>();
        pendingRequests.put(payment.getTransactionId(), future);
        
        // Step 3: Send to broker for fraud check
        logger.info("Sending payment to broker for fraud check: {}", payment.getTransactionId());
        try {
            String jsonPayment = objectMapper.writeValueAsString(payment);
            producerTemplate.sendBody(brokerEndpoint, jsonPayment);
        } catch (JsonProcessingException e) {
            pendingRequests.remove(payment.getTransactionId());
            logger.error("Error marshaling payment to JSON: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to marshal payment to JSON", e);
        }
        
        // Step 4: Wait for fraud check response
        logger.info("Waiting for fraud check response: {}", payment.getTransactionId());
        try {
            FraudCheckResult result = future.get(30, TimeUnit.SECONDS);
            
            // Step 5: Process the result
            if (result.isApproved()) {
                logger.info("Payment approved for transaction: {}", payment.getTransactionId());
                // Here you would typically update payment status, send notifications, etc.
            } else {
                logger.warn("Payment rejected for transaction: {} - Reason: {}", 
                           payment.getTransactionId(), result.getReason());
                // Here you would typically log the rejection, send notifications, etc.
            }
            
            return result;
        } catch (Exception e) {
            pendingRequests.remove(payment.getTransactionId());
            logger.error("Error waiting for fraud check response: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get fraud check response", e);
        } finally {
            pendingRequests.remove(payment.getTransactionId());
        }
    }
    
    /**
     * Handle fraud check response from broker.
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
    
    /**
     * Validates payment data according to business rules.
     * 
     * @param payment the payment to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePayment(Payment payment) {
        logger.info("Validating payment for transaction: {}", payment.getTransactionId());
        
        // Validate country codes
        validateCountryCode(payment.getPayerCountryCode(), "Payer");
        validateCountryCode(payment.getPayeeCountryCode(), "Payee");
        
        // Validate currency code
        validateCurrencyCode(payment.getCurrency());
        
        // Validate amount
        if (payment.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        
        // Validate execution date
        if (payment.getExecutionDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Execution date cannot be in the past");
        }
        
        logger.info("Payment validation passed for transaction: {}", payment.getTransactionId());
    }
    
    /**
     * Validates ISO alpha-3 country code.
     */
    private void validateCountryCode(String countryCode, String entity) {
        try {
            Locale locale = new Locale("", countryCode);
            if (locale.getCountry().isEmpty()) {
                throw new IllegalArgumentException(entity + " country code is not a valid ISO alpha-3 code: " + countryCode);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(entity + " country code is not a valid ISO alpha-3 code: " + countryCode);
        }
    }
    
    /**
     * Validates ISO 4217 currency code.
     */
    private void validateCurrencyCode(String currencyCode) {
        try {
            Currency.getInstance(currencyCode);
        } catch (Exception e) {
            throw new IllegalArgumentException("Currency code is not a valid ISO 4217 code: " + currencyCode);
        }
    }
} 