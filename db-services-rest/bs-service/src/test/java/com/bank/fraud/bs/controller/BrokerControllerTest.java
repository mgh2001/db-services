package com.bank.fraud.bs.controller;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.bs.service.BrokerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrokerControllerTest {

    @Mock
    private BrokerService brokerService;

    private BrokerController brokerController;

    @BeforeEach
    void setUp() {
        brokerController = new BrokerController(brokerService);
    }

    @Test
    void shouldProcessPaymentSuccessfully() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult expectedResult = createApprovedResult();
        
        when(brokerService.processPayment(payment)).thenReturn(expectedResult);

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResult, response.getBody());
        
        verify(brokerService).processPayment(payment);
    }

    @Test
    void shouldHandleRejectedPayment() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult rejectedResult = createRejectedResult();
        
        when(brokerService.processPayment(payment)).thenReturn(rejectedResult);

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(rejectedResult, response.getBody());
        assertFalse(response.getBody().isApproved());
        
        verify(brokerService).processPayment(payment);
    }

    @Test
    void shouldHandleBrokerServiceException() {
        // Given
        Payment payment = createValidPayment();
        when(brokerService.processPayment(payment))
            .thenThrow(new RuntimeException("Service unavailable"));

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        FraudCheckResult errorResult = response.getBody();
        assertNotNull(errorResult);
        assertEquals(payment.getTransactionId(), errorResult.getTransactionId());
        assertFalse(errorResult.isApproved());
        assertEquals("Payment processing failed: Service unavailable", errorResult.getReason());
        
        verify(brokerService).processPayment(payment);
    }

    @Test
    void shouldHandleValidationException() {
        // Given
        Payment payment = createValidPayment();
        when(brokerService.processPayment(payment))
            .thenThrow(new IllegalArgumentException("Invalid payment data"));

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        FraudCheckResult errorResult = response.getBody();
        assertNotNull(errorResult);
        assertEquals("Payment processing failed: Invalid payment data", errorResult.getReason());
    }

    @Test
    void shouldHandleNullPayment() {
        // Given
        Payment payment = null;

        // When & Then
        // The @Valid annotation should prevent null payments from reaching the method
        // If somehow a null payment gets through, it will throw NullPointerException
        // This is expected behavior since @Valid should prevent null payments
        assertThrows(NullPointerException.class, () -> brokerController.processPayment(payment));
        
        // Verify that the service is never called
        verify(brokerService, never()).processPayment(any());
    }

    @Test
    void shouldReturnHealthCheck() {
        // When
        ResponseEntity<Map<String, String>> response = brokerController.health();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        Map<String, String> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("UP", responseBody.get("status"));
        assertEquals("Broker System", responseBody.get("service"));
    }

    @Test
    void shouldHandleJMSException() {
        // Given
        Payment payment = createValidPayment();
        when(brokerService.processPayment(payment))
            .thenThrow(new RuntimeException("JMS connection failed"));

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        FraudCheckResult errorResult = response.getBody();
        assertNotNull(errorResult);
        assertEquals("Payment processing failed: JMS connection failed", errorResult.getReason());
    }

    @Test
    void shouldHandleTimeoutException() {
        // Given
        Payment payment = createValidPayment();
        when(brokerService.processPayment(payment))
            .thenThrow(new RuntimeException("FCS service timeout"));

        // When
        ResponseEntity<FraudCheckResult> response = brokerController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        FraudCheckResult errorResult = response.getBody();
        assertNotNull(errorResult);
        assertEquals("Payment processing failed: FCS service timeout", errorResult.getReason());
    }

    private Payment createValidPayment() {
        Payment payment = new Payment();
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setPayerName("John Doe");
        payment.setPayerBank("Chase Bank");
        payment.setPayerCountryCode("USA");
        payment.setPayerAccount("1234567890");
        payment.setPayeeName("Jane Smith");
        payment.setPayeeBank("Wells Fargo");
        payment.setPayeeCountryCode("USA");
        payment.setPayeeAccount("0987654321");
        payment.setPaymentInstruction("Payment for services");
        payment.setExecutionDate(LocalDate.now().plusDays(1));
        payment.setAmount(new BigDecimal("1000.50"));
        payment.setCurrency("USD");
        payment.setCreationTimestamp(LocalDateTime.now());
        return payment;
    }

    private FraudCheckResult createApprovedResult() {
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setApproved(true);
        result.setMessage("Payment approved");
        result.setReason("No fraud detected");
        return result;
    }

    private FraudCheckResult createRejectedResult() {
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setApproved(false);
        result.setMessage("Payment rejected");
        result.setReason("Fraud detected");
        return result;
    }
} 