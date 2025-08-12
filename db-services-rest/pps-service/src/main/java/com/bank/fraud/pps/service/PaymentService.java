package com.bank.fraud.pps.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Currency;
import java.util.Locale;

/**
 * Service for payment processing and fraud check integration via REST API.
 * Uses internal messaging for other components.
 */
@Service
public class PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final RestTemplate restTemplate;
    
    @Value("${pps.bs.url:http://localhost:8081}")
    private String bsUrl;
    
    @Value("${pps.bs.endpoint:/api/v1/broker/process-payment}")
    private String bsEndpoint;
    
    @Autowired
    public PaymentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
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
        
        // Step 2: Send to broker for fraud check via REST API
        logger.info("Sending payment to broker for fraud check: {}", payment.getTransactionId());
        try {
            FraudCheckResult result = sendToBroker(payment);
            
            // Step 3: Process the result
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
            logger.error("Error processing payment for transaction: {}", payment.getTransactionId(), e);
            throw new RuntimeException("Failed to process payment", e);
        }
    }
    
    /**
     * Send payment to broker for fraud check via REST API.
     * 
     * @param payment the payment to check
     * @return fraud check result
     */
    private FraudCheckResult sendToBroker(Payment payment) {
        String url = bsUrl + bsEndpoint;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Payment> request = new HttpEntity<>(payment, headers);
        
        logger.info("Sending REST request to broker: {}", url);
        
        try {
            ResponseEntity<FraudCheckResult> response = restTemplate.postForEntity(
                url, request, FraudCheckResult.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                logger.info("Received successful response from broker for transaction: {}", 
                           payment.getTransactionId());
                return response.getBody();
            } else {
                logger.error("Received error response from broker: {}", response.getStatusCode());
                throw new RuntimeException("Broker returned error status: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            logger.error("Error calling broker REST API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to call broker REST API", e);
        }
    }
    
    /**
     * Validate payment data.
     * 
     * @param payment the payment to validate
     */
    private void validatePayment(Payment payment) {
        if (payment.getAmount() == null || payment.getAmount().doubleValue() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0");
        }
        
        if (payment.getCurrency() == null || payment.getCurrency().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment currency is required");
        }
        
        validateCountryCode(payment.getPayerCountryCode(), "payer");
        validateCountryCode(payment.getPayeeCountryCode(), "payee");
        validateCurrencyCode(payment.getCurrency());
    }
    
    /**
     * Validate country code format.
     * 
     * @param countryCode the country code to validate
     * @param entity the entity name for error message
     */
    private void validateCountryCode(String countryCode, String entity) {
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException(entity + " country code is required");
        }
        
        if (!countryCode.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException(entity + " country code must be a valid ISO alpha-3 code");
        }
    }
    
    /**
     * Validate currency code format.
     * 
     * @param currencyCode the currency code to validate
     */
    private void validateCurrencyCode(String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency code is required");
        }
        
        if (!currencyCode.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Currency code must be a valid ISO 4217 code");
        }
        
        try {
            Currency.getInstance(currencyCode);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid currency code: " + currencyCode);
        }
    }
} 