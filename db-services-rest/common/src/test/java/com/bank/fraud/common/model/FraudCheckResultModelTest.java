package com.bank.fraud.common.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FraudCheckResultModelTest {

    @Test
    void shouldCreateValidFraudCheckResult() {
        // Given
        String transactionId = UUID.randomUUID().toString();
        boolean approved = true;
        String message = "Payment approved";
        String reason = "No fraud detected";
        LocalDateTime timestamp = LocalDateTime.now();

        // When
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId(transactionId);
        result.setApproved(approved);
        result.setMessage(message);
        result.setReason(reason);
        result.setCheckTimestamp(timestamp);

        // Then
        assertEquals(transactionId, result.getTransactionId());
        assertEquals(approved, result.isApproved());
        assertEquals(message, result.getMessage());
        assertEquals(reason, result.getReason());
        assertEquals(timestamp, result.getCheckTimestamp());
    }

    @Test
    void shouldHandleNullFields() {
        // Given
        FraudCheckResult result = new FraudCheckResult();

        // When & Then
        assertNull(result.getTransactionId());
        assertFalse(result.isApproved()); // boolean defaults to false
        assertNull(result.getMessage());
        assertNull(result.getReason());
        // checkTimestamp is set to current time in default constructor
        assertNotNull(result.getCheckTimestamp());
    }

    @Test
    void shouldHandleApprovedResult() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setApproved(true);
        result.setMessage("Payment approved");
        result.setReason("No fraud detected");

        // When & Then
        assertTrue(result.isApproved());
        assertEquals("Payment approved", result.getMessage());
        assertEquals("No fraud detected", result.getReason());
    }

    @Test
    void shouldHandleRejectedResult() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setApproved(false);
        result.setMessage("Payment rejected");
        result.setReason("Fraud detected");

        // When & Then
        assertFalse(result.isApproved());
        assertEquals("Payment rejected", result.getMessage());
        assertEquals("Fraud detected", result.getReason());
    }

    @Test
    void shouldHandleEmptyMessage() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setMessage("");

        // When & Then
        assertEquals("", result.getMessage());
    }

    @Test
    void shouldHandleEmptyReason() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId("test-transaction");
        result.setReason("");

        // When & Then
        assertEquals("", result.getReason());
    }

    @Test
    void shouldHandleLongMessage() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        String longMessage = "This is a very long message that contains detailed information about the fraud check result and should be handled properly by the system";
        result.setMessage(longMessage);

        // When & Then
        assertEquals(longMessage, result.getMessage());
    }

    @Test
    void shouldHandleSpecialCharactersInMessage() {
        // Given
        FraudCheckResult result = new FraudCheckResult();
        String specialMessage = "Payment rejected due to suspicious activity: @#$%^&*()_+{}|:<>?[]\\;'\",./<>?";
        result.setMessage(specialMessage);

        // When & Then
        assertEquals(specialMessage, result.getMessage());
    }

    @Test
    void shouldHandleTimestampChanges() {
        // Given
        FraudCheckResult result = createSampleResult();
        LocalDateTime originalTimestamp = result.getCheckTimestamp();
        LocalDateTime newTimestamp = LocalDateTime.now().plusHours(1);

        // When
        result.setCheckTimestamp(newTimestamp);

        // Then
        assertNotEquals(originalTimestamp, result.getCheckTimestamp());
        assertEquals(newTimestamp, result.getCheckTimestamp());
    }

    @Test
    void shouldHandleNullTimestamp() {
        // Given
        FraudCheckResult result = createSampleResult();
        LocalDateTime originalTimestamp = result.getCheckTimestamp();

        // When
        result.setCheckTimestamp(null);

        // Then
        assertNotEquals(originalTimestamp, result.getCheckTimestamp());
        assertNull(result.getCheckTimestamp());
    }

    @Test
    void shouldHaveMeaningfulToString() {
        // Given
        FraudCheckResult result = createSampleResult();

        // When
        String toString = result.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains(result.getTransactionId()));
        assertTrue(toString.contains(String.valueOf(result.isApproved())));
        assertTrue(toString.contains(result.getMessage()));
        assertTrue(toString.contains(result.getReason()));
    }

    private FraudCheckResult createSampleResult() {
        FraudCheckResult result = new FraudCheckResult();
        result.setTransactionId(UUID.randomUUID().toString());
        result.setApproved(true);
        result.setMessage("Payment approved");
        result.setReason("No fraud detected");
        result.setCheckTimestamp(LocalDateTime.now());
        return result;
    }
} 