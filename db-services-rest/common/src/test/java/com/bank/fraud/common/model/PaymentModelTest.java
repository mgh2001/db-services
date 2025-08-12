package com.bank.fraud.common.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PaymentModelTest {

    @Test
    void shouldCreateValidPayment() {
        // Given
        String transactionId = UUID.randomUUID().toString();
        String payerName = "John Doe";
        String payerBank = "Chase Bank";
        String payerCountryCode = "USA";
        String payerAccount = "1234567890";
        String payeeName = "Jane Smith";
        String payeeBank = "Wells Fargo";
        String payeeCountryCode = "USA";
        String payeeAccount = "0987654321";
        String paymentInstruction = "Payment for services";
        LocalDate executionDate = LocalDate.now().plusDays(1);
        BigDecimal amount = new BigDecimal("1000.50");
        String currency = "USD";
        LocalDateTime creationTimestamp = LocalDateTime.now();

        // When
        Payment payment = new Payment();
        payment.setTransactionId(transactionId);
        payment.setPayerName(payerName);
        payment.setPayerBank(payerBank);
        payment.setPayerCountryCode(payerCountryCode);
        payment.setPayerAccount(payerAccount);
        payment.setPayeeName(payeeName);
        payment.setPayeeBank(payeeBank);
        payment.setPayeeCountryCode(payeeCountryCode);
        payment.setPayeeAccount(payeeAccount);
        payment.setPaymentInstruction(paymentInstruction);
        payment.setExecutionDate(executionDate);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setCreationTimestamp(creationTimestamp);

        // Then
        assertEquals(transactionId, payment.getTransactionId());
        assertEquals(payerName, payment.getPayerName());
        assertEquals(payerBank, payment.getPayerBank());
        assertEquals(payerCountryCode, payment.getPayerCountryCode());
        assertEquals(payerAccount, payment.getPayerAccount());
        assertEquals(payeeName, payment.getPayeeName());
        assertEquals(payeeBank, payment.getPayeeBank());
        assertEquals(payeeCountryCode, payment.getPayeeCountryCode());
        assertEquals(payeeAccount, payment.getPayeeAccount());
        assertEquals(paymentInstruction, payment.getPaymentInstruction());
        assertEquals(executionDate, payment.getExecutionDate());
        assertEquals(amount, payment.getAmount());
        assertEquals(currency, payment.getCurrency());
        assertEquals(creationTimestamp, payment.getCreationTimestamp());
    }

    @Test
    void shouldHandleNullFields() {
        // Given
        Payment payment = new Payment();

        // When & Then
        // transactionId is set to random UUID in default constructor
        assertNotNull(payment.getTransactionId());
        // creationTimestamp is set to current time in default constructor
        assertNotNull(payment.getCreationTimestamp());
        assertNull(payment.getPayerName());
        assertNull(payment.getPayerBank());
        assertNull(payment.getPayerCountryCode());
        assertNull(payment.getPayerAccount());
        assertNull(payment.getPayeeName());
        assertNull(payment.getPayeeBank());
        assertNull(payment.getPayeeCountryCode());
        assertNull(payment.getPayeeAccount());
        assertNull(payment.getPaymentInstruction());
        assertNull(payment.getExecutionDate());
        assertNull(payment.getAmount());
        assertNull(payment.getCurrency());
    }

    @Test
    void shouldHandleZeroAmount() {
        // Given
        Payment payment = new Payment();
        BigDecimal zeroAmount = BigDecimal.ZERO;

        // When
        payment.setAmount(zeroAmount);

        // Then
        assertEquals(zeroAmount, payment.getAmount());
    }

    @Test
    void shouldHandleNegativeAmount() {
        // Given
        Payment payment = new Payment();
        BigDecimal negativeAmount = new BigDecimal("-100.00");

        // When
        payment.setAmount(negativeAmount);

        // Then
        assertEquals(negativeAmount, payment.getAmount());
    }

    @Test
    void shouldHandlePastExecutionDate() {
        // Given
        Payment payment = new Payment();
        LocalDate pastDate = LocalDate.now().minusDays(1);

        // When
        payment.setExecutionDate(pastDate);

        // Then
        assertEquals(pastDate, payment.getExecutionDate());
    }

    @Test
    void shouldHandleFutureExecutionDate() {
        // Given
        Payment payment = new Payment();
        LocalDate futureDate = LocalDate.now().plusDays(30);

        // When
        payment.setExecutionDate(futureDate);

        // Then
        assertEquals(futureDate, payment.getExecutionDate());
    }

    @Test
    void shouldHaveMeaningfulToString() {
        // Given
        Payment payment = createSamplePayment();

        // When
        String toString = payment.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains(payment.getTransactionId()));
        assertTrue(toString.contains(payment.getPayerName()));
        assertTrue(toString.contains(payment.getPayeeName()));
        assertTrue(toString.contains(payment.getAmount().toString()));
        assertTrue(toString.contains(payment.getCurrency()));
    }

    private Payment createSamplePayment() {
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