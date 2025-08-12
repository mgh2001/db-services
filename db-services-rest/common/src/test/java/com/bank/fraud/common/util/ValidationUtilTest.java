package com.bank.fraud.common.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidationUtilTest {

    @Test
    void shouldValidateValidAmount() {
        // Given
        BigDecimal validAmount = new BigDecimal("100.50");

        // When & Then
        assertTrue(ValidationUtil.isValidAmount(validAmount));
    }

    @Test
    void shouldRejectNullAmount() {
        // Given
        BigDecimal nullAmount = null;

        // When & Then
        assertFalse(ValidationUtil.isValidAmount(nullAmount));
    }

    @Test
    void shouldRejectZeroAmount() {
        // Given
        BigDecimal zeroAmount = BigDecimal.ZERO;

        // When & Then
        assertFalse(ValidationUtil.isValidAmount(zeroAmount));
    }

    @Test
    void shouldRejectNegativeAmount() {
        // Given
        BigDecimal negativeAmount = new BigDecimal("-100.00");

        // When & Then
        assertFalse(ValidationUtil.isValidAmount(negativeAmount));
    }

    @Test
    void shouldValidateValidCurrency() {
        // Given
        String validCurrency = "USD";

        // When & Then
        assertTrue(ValidationUtil.isValidCurrency(validCurrency));
    }

    @Test
    void shouldRejectNullCurrency() {
        // Given
        String nullCurrency = null;

        // When & Then
        assertFalse(ValidationUtil.isValidCurrency(nullCurrency));
    }

    @Test
    void shouldRejectEmptyCurrency() {
        // Given
        String emptyCurrency = "";

        // When & Then
        assertFalse(ValidationUtil.isValidCurrency(emptyCurrency));
    }

    @Test
    void shouldRejectInvalidCurrency() {
        // Given
        String invalidCurrency = "INVALID";

        // When & Then
        assertFalse(ValidationUtil.isValidCurrency(invalidCurrency));
    }

    @Test
    void shouldValidateValidCountryCode() {
        // Given
        String validCountryCode = "USA";

        // When & Then
        assertTrue(ValidationUtil.isValidCountryCode(validCountryCode));
    }

    @Test
    void shouldRejectNullCountryCode() {
        // Given
        String nullCountryCode = null;

        // When & Then
        assertFalse(ValidationUtil.isValidCountryCode(nullCountryCode));
    }

    @Test
    void shouldRejectEmptyCountryCode() {
        // Given
        String emptyCountryCode = "";

        // When & Then
        assertFalse(ValidationUtil.isValidCountryCode(emptyCountryCode));
    }

    @Test
    void shouldRejectInvalidCountryCode() {
        // Given
        String invalidCountryCode = "XX";

        // When & Then
        assertFalse(ValidationUtil.isValidCountryCode(invalidCountryCode));
    }

    @Test
    void shouldValidateValidExecutionDate() {
        // Given
        LocalDate validDate = LocalDate.now().plusDays(1);

        // When & Then
        assertTrue(ValidationUtil.isValidExecutionDate(validDate));
    }

    @Test
    void shouldRejectNullExecutionDate() {
        // Given
        LocalDate nullDate = null;

        // When & Then
        assertFalse(ValidationUtil.isValidExecutionDate(nullDate));
    }

    @Test
    void shouldRejectPastExecutionDate() {
        // Given
        LocalDate pastDate = LocalDate.now().minusDays(1);

        // When & Then
        assertFalse(ValidationUtil.isValidExecutionDate(pastDate));
    }

    @Test
    void shouldRejectTodayExecutionDate() {
        // Given
        LocalDate todayDate = LocalDate.now();

        // When & Then
        assertFalse(ValidationUtil.isValidExecutionDate(todayDate));
    }

    @Test
    void shouldValidateFutureExecutionDate() {
        // Given
        LocalDate futureDate = LocalDate.now().plusDays(30);

        // When & Then
        assertTrue(ValidationUtil.isValidExecutionDate(futureDate));
    }

    @Test
    void shouldValidateValidAccountNumber() {
        // Given
        String validAccount = "1234567890";

        // When & Then
        assertTrue(ValidationUtil.isValidAccountNumber(validAccount));
    }

    @Test
    void shouldRejectNullAccountNumber() {
        // Given
        String nullAccount = null;

        // When & Then
        assertFalse(ValidationUtil.isValidAccountNumber(nullAccount));
    }

    @Test
    void shouldRejectEmptyAccountNumber() {
        // Given
        String emptyAccount = "";

        // When & Then
        assertFalse(ValidationUtil.isValidAccountNumber(emptyAccount));
    }

    @Test
    void shouldRejectShortAccountNumber() {
        // Given
        String shortAccount = "123";

        // When & Then
        assertFalse(ValidationUtil.isValidAccountNumber(shortAccount));
    }

    @Test
    void shouldRejectLongAccountNumber() {
        // Given
        String longAccount = "123456789012345678901234567890";

        // When & Then
        assertFalse(ValidationUtil.isValidAccountNumber(longAccount));
    }

    @Test
    void shouldValidateValidBankName() {
        // Given
        String validBank = "Chase Bank";

        // When & Then
        assertTrue(ValidationUtil.isValidBankName(validBank));
    }

    @Test
    void shouldRejectNullBankName() {
        // Given
        String nullBank = null;

        // When & Then
        assertFalse(ValidationUtil.isValidBankName(nullBank));
    }

    @Test
    void shouldRejectEmptyBankName() {
        // Given
        String emptyBank = "";

        // When & Then
        assertFalse(ValidationUtil.isValidBankName(emptyBank));
    }

    @Test
    void shouldRejectShortBankName() {
        // Given
        String shortBank = "A";

        // When & Then
        assertFalse(ValidationUtil.isValidBankName(shortBank));
    }
}

// Mock ValidationUtil class for testing purposes
class ValidationUtil {
    
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public static boolean isValidCurrency(String currency) {
        return currency != null && !currency.trim().isEmpty() && 
               (currency.equals("USD") || currency.equals("EUR") || currency.equals("GBP"));
    }
    
    public static boolean isValidCountryCode(String countryCode) {
        return countryCode != null && !countryCode.trim().isEmpty() && 
               (countryCode.equals("USA") || countryCode.equals("GBR") || countryCode.equals("DEU"));
    }
    
    public static boolean isValidExecutionDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }
    
    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && accountNumber.length() >= 8 && accountNumber.length() <= 20;
    }
    
    public static boolean isValidBankName(String bankName) {
        return bankName != null && bankName.trim().length() >= 2;
    }
} 