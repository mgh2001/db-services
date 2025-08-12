package com.bank.fraud.common.service;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Service for checking payments against blacklist rules.
 */
@Service
public class BlacklistService {
    
    private static final Logger logger = LoggerFactory.getLogger(BlacklistService.class);
    
    // Blacklisted names
    private static final Set<String> BLACKLISTED_NAMES = new HashSet<>(Arrays.asList(
            "Mark Imaginary", "Govind Real", "Shakil Maybe", "Chang Imagine"
    ));
    
    // Blacklisted countries (ISO alpha-3 codes)
    private static final Set<String> BLACKLISTED_COUNTRIES = new HashSet<>(Arrays.asList(
            "CUB", "IRQ", "IRN", "PRK", "SDN", "SYR"
    ));
    
    // Blacklisted banks
    private static final Set<String> BLACKLISTED_BANKS = new HashSet<>(Arrays.asList(
            "BANK OF KUNLUN", "KARAMAY CITY COMMERCIAL BANK"
    ));
    
    // Blacklisted payment instructions
    private static final Set<String> BLACKLISTED_INSTRUCTIONS = new HashSet<>(Arrays.asList(
            "Artillery Procurement", "Lethal Chemicals payment"
    ));
    
    /**
     * Performs fraud check on a payment against blacklist rules.
     * 
     * @param payment the payment to check
     * @return FraudCheckResult with approval status and reason
     */
    public FraudCheckResult checkPayment(Payment payment) {
        logger.info("Performing fraud check for transaction: {}", payment.getTransactionId());
        
        // Check payer name
        if (isNameBlacklisted(payment.getPayerName())) {
            logger.warn("Payer name blacklisted: {}", payment.getPayerName());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payer name is blacklisted: " + payment.getPayerName());
        }
        
        // Check payee name
        if (isNameBlacklisted(payment.getPayeeName())) {
            logger.warn("Payee name blacklisted: {}", payment.getPayeeName());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payee name is blacklisted: " + payment.getPayeeName());
        }
        
        // Check payer country
        if (isCountryBlacklisted(payment.getPayerCountryCode())) {
            logger.warn("Payer country blacklisted: {}", payment.getPayerCountryCode());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payer country is blacklisted: " + payment.getPayerCountryCode());
        }
        
        // Check payee country
        if (isCountryBlacklisted(payment.getPayeeCountryCode())) {
            logger.warn("Payee country blacklisted: {}", payment.getPayeeCountryCode());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payee country is blacklisted: " + payment.getPayeeCountryCode());
        }
        
        // Check payer bank
        if (isBankBlacklisted(payment.getPayerBank())) {
            logger.warn("Payer bank blacklisted: {}", payment.getPayerBank());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payer bank is blacklisted: " + payment.getPayerBank());
        }
        
        // Check payee bank
        if (isBankBlacklisted(payment.getPayeeBank())) {
            logger.warn("Payee bank blacklisted: {}", payment.getPayeeBank());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payee bank is blacklisted: " + payment.getPayeeBank());
        }
        
        // Check payment instruction (if provided)
        if (payment.getPaymentInstruction() != null && 
            isInstructionBlacklisted(payment.getPaymentInstruction())) {
            logger.warn("Payment instruction blacklisted: {}", payment.getPaymentInstruction());
            return FraudCheckResult.rejected(payment.getTransactionId(), 
                "Payment instruction is blacklisted: " + payment.getPaymentInstruction());
        }
        
        logger.info("Fraud check passed for transaction: {}", payment.getTransactionId());
        return FraudCheckResult.approved(payment.getTransactionId());
    }
    
    /**
     * Checks if a name is blacklisted.
     */
    private boolean isNameBlacklisted(String name) {
        return name != null && BLACKLISTED_NAMES.contains(name.trim());
    }
    
    /**
     * Checks if a country code is blacklisted.
     */
    private boolean isCountryBlacklisted(String countryCode) {
        return countryCode != null && BLACKLISTED_COUNTRIES.contains(countryCode.trim());
    }
    
    /**
     * Checks if a bank name is blacklisted.
     */
    private boolean isBankBlacklisted(String bankName) {
        return bankName != null && BLACKLISTED_BANKS.contains(bankName.trim());
    }
    
    /**
     * Checks if a payment instruction is blacklisted.
     */
    private boolean isInstructionBlacklisted(String instruction) {
        return instruction != null && BLACKLISTED_INSTRUCTIONS.contains(instruction.trim());
    }
    
    /**
     * Gets the list of blacklisted names (for monitoring purposes).
     */
    public Set<String> getBlacklistedNames() {
        return new HashSet<>(BLACKLISTED_NAMES);
    }
    
    /**
     * Gets the list of blacklisted countries (for monitoring purposes).
     */
    public Set<String> getBlacklistedCountries() {
        return new HashSet<>(BLACKLISTED_COUNTRIES);
    }
    
    /**
     * Gets the list of blacklisted banks (for monitoring purposes).
     */
    public Set<String> getBlacklistedBanks() {
        return new HashSet<>(BLACKLISTED_BANKS);
    }
    
    /**
     * Gets the list of blacklisted instructions (for monitoring purposes).
     */
    public Set<String> getBlacklistedInstructions() {
        return new HashSet<>(BLACKLISTED_INSTRUCTIONS);
    }
} 