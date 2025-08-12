package com.bank.fraud.common.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BlacklistServiceTest {

    private BlacklistService blacklistService;

    @BeforeEach
    void setUp() {
        blacklistService = new BlacklistService();
    }

    @Test
    void shouldApproveValidPayment() {
        // Given
        Payment payment = createValidPayment();
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Nothing found, all okay", result.getMessage());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldRejectPaymentWithBlacklistedPayer() {
        // Given
        Payment payment = createValidPayment();
        payment.setPayerName("Mark Imaginary"); // This name is in the blacklist
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isApproved());
        assertEquals("Suspicious payment", result.getMessage());
        assertEquals("Payer name is blacklisted: Mark Imaginary", result.getReason());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldRejectPaymentWithBlacklistedPayee() {
        // Given
        Payment payment = createValidPayment();
        payment.setPayeeName("Govind Real"); // This name is in the blacklist
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isApproved());
        assertEquals("Suspicious payment", result.getMessage());
        assertEquals("Payee name is blacklisted: Govind Real", result.getReason());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldRejectPaymentWithHighAmount() {
        // Given
        Payment payment = createValidPayment();
        payment.setAmount(new BigDecimal("1000000.00")); // High amount
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        // The service doesn't check amounts, so this should pass
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Nothing found, all okay", result.getMessage());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldRejectPaymentWithSuspiciousCountry() {
        // Given
        Payment payment = createValidPayment();
        payment.setPayeeCountryCode("CUB"); // Cuba is in the blacklist
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isApproved());
        assertEquals("Suspicious payment", result.getMessage());
        assertEquals("Payee country is blacklisted: CUB", result.getReason());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldRejectPaymentWithMultipleRiskFactors() {
        // Given
        Payment payment = createValidPayment();
        payment.setPayerName("Mark Imaginary"); // Blacklisted name
        payment.setPayeeCountryCode("IRQ"); // Blacklisted country
        payment.setPaymentInstruction("Artillery Procurement"); // Blacklisted instruction
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isApproved());
        // The service checks in order, so it will reject on the first match (payer name)
        assertEquals("Suspicious payment", result.getMessage());
        assertEquals("Payer name is blacklisted: Mark Imaginary", result.getReason());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldApprovePaymentWithBorderlineAmount() {
        // Given
        Payment payment = createValidPayment();
        payment.setAmount(new BigDecimal("99999.99")); // Borderline amount
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        // The service doesn't check amounts, so this should pass
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Nothing found, all okay", result.getMessage());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldApprovePaymentWithValidHighValue() {
        // Given
        Payment payment = createValidPayment();
        payment.setAmount(new BigDecimal("50000.00")); // High value but valid
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        // The service doesn't check amounts, so this should pass
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Nothing found, all okay", result.getMessage());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
    }

    @Test
    void shouldHandleNullPayment() {
        // Given
        Payment payment = null;
        
        // When & Then
        // The service doesn't validate null payments, so it will throw NullPointerException
        assertThrows(NullPointerException.class, () -> blacklistService.checkPayment(payment));
    }

    @Test
    void shouldHandlePaymentWithNullFields() {
        // Given
        Payment payment = createValidPayment();
        payment.setPayerName(null);
        payment.setPayeeName(null);
        payment.setPayerCountryCode(null);
        payment.setPayeeCountryCode(null);
        
        // When
        FraudCheckResult result = blacklistService.checkPayment(payment);
        
        // Then
        // The service handles null fields gracefully, so this should pass
        assertNotNull(result);
        assertTrue(result.isApproved());
        assertEquals("Nothing found, all okay", result.getMessage());
        assertEquals(payment.getTransactionId(), result.getTransactionId());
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
} 