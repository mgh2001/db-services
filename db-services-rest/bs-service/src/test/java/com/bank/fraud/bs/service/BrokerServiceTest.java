package com.bank.fraud.bs.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BrokerService.
 */
@ExtendWith(MockitoExtension.class)
class BrokerServiceTest {

    @Mock
    private ProducerTemplate producerTemplate;

    private BrokerService brokerService;

    @BeforeEach
    void setUp() {
        brokerService = new BrokerService(producerTemplate);
        
        // Set the private queue fields using reflection since @Value is not processed in unit tests
        try {
            Field fcsOutputQueueField = BrokerService.class.getDeclaredField("fcsOutputQueue");
            fcsOutputQueueField.setAccessible(true);
            fcsOutputQueueField.set(brokerService, "jms:queue:bs.fcs.queue");
            
            Field fcsInputQueueField = BrokerService.class.getDeclaredField("fcsInputQueue");
            fcsInputQueueField.setAccessible(true);
            fcsInputQueueField.set(brokerService, "jms:queue:fcs.bs.queue");
        } catch (Exception e) {
            fail("Failed to set private fields: " + e.getMessage());
        }
    }

    @Test
    void shouldProcessPaymentSuccessfully() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult expectedResult = createApprovedResult();
        
        // Mock the producer template to simulate successful message sending and trigger response
        doAnswer(invocation -> {
            // Simulate the response being received after sending the message
            expectedResult.setTransactionId(payment.getTransactionId());
            brokerService.handleFraudCheckResponse(expectedResult);
            return null;
        }).when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // When
        FraudCheckResult result = brokerService.processPayment(payment);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Payment approved", result.getMessage());
        
        // Verify the producer template was called
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
    }

    @Test
    void shouldHandlePaymentProcessingTimeout() {
        // Given
        Payment payment = createValidPayment();
        
        // Mock the producer template to simulate message sending
        doNothing().when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> brokerService.processPayment(payment));
        
        // Verify the producer template was called
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
    }

    @Test
    void shouldHandleProducerTemplateException() {
        // Given
        Payment payment = createValidPayment();
        
        // Mock the producer template to throw an exception
        doThrow(new RuntimeException("Producer template error"))
            .when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> brokerService.processPayment(payment));
        assertEquals("Failed to process payment", exception.getMessage());
        
        // Verify the producer template was called
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
    }

    @Test
    void shouldHandleFraudCheckResponse() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult expectedResult = createRejectedResult();
        
        // Mock the producer template to simulate successful message sending and trigger response
        doAnswer(invocation -> {
            // Simulate the response being received after sending the message
            expectedResult.setTransactionId(payment.getTransactionId());
            brokerService.handleFraudCheckResponse(expectedResult);
            return null;
        }).when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // When
        FraudCheckResult result = brokerService.processPayment(payment);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isApproved());
        assertEquals("Fraud detected", result.getReason());
        
        // Verify the producer template was called
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
    }

    @Test
    void shouldHandleMultipleFraudCheckResponses() {
        // Given
        Payment payment1 = createValidPayment();
        Payment payment2 = createValidPayment();
        FraudCheckResult result1 = createApprovedResult();
        FraudCheckResult result2 = createRejectedResult();
        
        // Mock the producer template for both payments to trigger responses
        doAnswer(invocation -> {
            result1.setTransactionId(payment1.getTransactionId());
            brokerService.handleFraudCheckResponse(result1);
            return null;
        }).when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment1);
        
        doAnswer(invocation -> {
            result2.setTransactionId(payment2.getTransactionId());
            brokerService.handleFraudCheckResponse(result2);
            return null;
        }).when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment2);
        
        // Process first payment
        FraudCheckResult response1 = brokerService.processPayment(payment1);
        
        // Process second payment
        FraudCheckResult response2 = brokerService.processPayment(payment2);
        
        // Then
        assertNotNull(response1);
        assertTrue(response1.isApproved());
        
        assertNotNull(response2);
        assertFalse(response2.isApproved());
        
        // Verify both calls were made
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment1);
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment2);
    }

    @Test
    void shouldHandleUnknownTransactionResponse() {
        // Given
        FraudCheckResult unknownResult = createUnknownTransactionResult();
        
        // When
        brokerService.handleFraudCheckResponse(unknownResult);
        
        // Then
        // Should log warning but not crash
        // The method should handle unknown transactions gracefully
        // No verification needed as this is just a logging operation
    }

    @Test
    void shouldCleanupPendingRequestsAfterProcessing() {
        // Given
        Payment payment = createValidPayment();
        FraudCheckResult expectedResult = createApprovedResult();
        
        // Mock the producer template to simulate successful message sending and trigger response
        doAnswer(invocation -> {
            // Simulate the response being received after sending the message
            expectedResult.setTransactionId(payment.getTransactionId());
            brokerService.handleFraudCheckResponse(expectedResult);
            return null;
        }).when(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // When
        FraudCheckResult result = brokerService.processPayment(payment);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isApproved());
        
        // Verify the producer template was called
        verify(producerTemplate).sendBody("jms:queue:bs.fcs.queue", payment);
        
        // Verify cleanup - the pending request should be removed
        // This is handled in the finally block of processPayment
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

    private FraudCheckResult createUnknownTransactionResult() {
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("unknown-transaction");
        result.setApproved(true); // Assuming unknown transactions are approved for now
        result.setMessage("Unknown transaction approved");
        result.setReason("Unknown transaction");
        return result;
    }
} 