package com.bank.fraud.pps.controller;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.pps.service.PaymentService;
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
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    private PaymentController paymentController;

    @BeforeEach
    void setUp() {
        paymentController = new PaymentController(paymentService);
    }

    @Test
    void shouldProcessPaymentSuccessfully() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult fraudResult = createApprovedResult();
        
        when(paymentService.processPayment(payment)).thenReturn(fraudResult);

        // When
        ResponseEntity<Map<String, Object>> response = paymentController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(payment.getTransactionId(), responseBody.get("transactionId"));
        assertEquals("APPROVED", responseBody.get("status"));
        assertEquals(fraudResult.getMessage(), responseBody.get("message"));
        assertEquals(fraudResult, responseBody.get("fraudCheckResult"));
        
        verify(paymentService).processPayment(payment);
    }

    @Test
    void shouldHandleRejectedPayment() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult fraudResult = createRejectedResult();
        
        when(paymentService.processPayment(payment)).thenReturn(fraudResult);

        // When
        ResponseEntity<Map<String, Object>> response = paymentController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("REJECTED", responseBody.get("status"));
        assertEquals(fraudResult.getMessage(), responseBody.get("message"));
    }

    @Test
    void shouldHandlePaymentServiceException() {
        // Given
        Payment payment = createValidPayment();
        when(paymentService.processPayment(payment))
            .thenThrow(new RuntimeException("Service unavailable"));

        // When
        ResponseEntity<Map<String, Object>> response = paymentController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(payment.getTransactionId(), responseBody.get("transactionId"));
        assertEquals("ERROR", responseBody.get("status"));
        assertEquals("Payment processing failed: Service unavailable", responseBody.get("message"));
        
        verify(paymentService).processPayment(payment);
    }

    @Test
    void shouldHandleValidationException() {
        // Given
        Payment payment = createValidPayment();
        when(paymentService.processPayment(payment))
            .thenThrow(new IllegalArgumentException("Invalid amount"));

        // When
        ResponseEntity<Map<String, Object>> response = paymentController.processPayment(payment);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("ERROR", responseBody.get("status"));
        assertEquals("Payment processing failed: Invalid amount", responseBody.get("message"));
    }

    @Test
    void shouldReturnHealthCheck() {
        // When
        ResponseEntity<Map<String, String>> response = paymentController.health();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        Map<String, String> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("UP", responseBody.get("status"));
        assertEquals("Payment Processing System", responseBody.get("service"));
    }

    @Test
    void shouldHandleNullPayment() {
        // Given
        Payment payment = null;

        // When & Then
        // The controller will throw NullPointerException when trying to access payment.getTransactionId()
        // This is expected behavior since @Valid should prevent null payments from reaching the method
        assertThrows(NullPointerException.class, () -> paymentController.processPayment(payment));
        
        // Verify that the service is never called
        verify(paymentService, never()).processPayment(any());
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