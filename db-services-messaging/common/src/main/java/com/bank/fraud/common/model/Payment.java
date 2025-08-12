package com.bank.fraud.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payment model representing the payment payload for fraud check processing.
 */
@XmlRootElement(name = "payment")
@XmlAccessorType(XmlAccessType.FIELD)
public class Payment {
    
    @NotNull(message = "Transaction ID is mandatory")
    @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", 
             message = "Transaction ID must be a valid UUID")
    @JsonProperty("transactionId")
    @XmlElement(name = "transactionId")
    private String transactionId;
    
    @NotBlank(message = "Payer name is mandatory")
    @Size(min = 1, max = 100, message = "Payer name must be between 1 and 100 characters")
    @JsonProperty("payerName")
    @XmlElement(name = "payerName")
    private String payerName;
    
    @NotBlank(message = "Payer bank is mandatory")
    @Size(min = 1, max = 100, message = "Payer bank must be between 1 and 100 characters")
    @JsonProperty("payerBank")
    @XmlElement(name = "payerBank")
    private String payerBank;
    
    @NotBlank(message = "Payer country code is mandatory")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Payer country code must be a valid ISO alpha-3 code")
    @JsonProperty("payerCountryCode")
    @XmlElement(name = "payerCountryCode")
    private String payerCountryCode;
    
    @NotBlank(message = "Payer account is mandatory")
    @Size(min = 1, max = 50, message = "Payer account must be between 1 and 50 characters")
    @JsonProperty("payerAccount")
    @XmlElement(name = "payerAccount")
    private String payerAccount;
    
    @NotBlank(message = "Payee name is mandatory")
    @Size(min = 1, max = 100, message = "Payee name must be between 1 and 100 characters")
    @JsonProperty("payeeName")
    @XmlElement(name = "payeeName")
    private String payeeName;
    
    @NotBlank(message = "Payee bank is mandatory")
    @Size(min = 1, max = 100, message = "Payee bank must be between 1 and 100 characters")
    @JsonProperty("payeeBank")
    @XmlElement(name = "payeeBank")
    private String payeeBank;
    
    @NotBlank(message = "Payee country code is mandatory")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Payee country code must be a valid ISO alpha-3 code")
    @JsonProperty("payeeCountryCode")
    @XmlElement(name = "payeeCountryCode")
    private String payeeCountryCode;
    
    @NotBlank(message = "Payee account is mandatory")
    @Size(min = 1, max = 50, message = "Payee account must be between 1 and 50 characters")
    @JsonProperty("payeeAccount")
    @XmlElement(name = "payeeAccount")
    private String payeeAccount;
    
    @Size(max = 200, message = "Payment instruction must not exceed 200 characters")
    @JsonProperty("paymentInstruction")
    @XmlElement(name = "paymentInstruction")
    private String paymentInstruction;
    
    @NotNull(message = "Execution date is mandatory")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("executionDate")
    @XmlElement(name = "executionDate")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate executionDate;
    
    @NotNull(message = "Amount is mandatory")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Amount must have up to 10 digits and 2 decimal places")
    @JsonProperty("amount")
    @XmlElement(name = "amount")
    private BigDecimal amount;
    
    @NotBlank(message = "Currency is mandatory")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid ISO 4217 code")
    @JsonProperty("currency")
    @XmlElement(name = "currency")
    private String currency;
    
    @NotNull(message = "Creation timestamp is mandatory")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @JsonProperty("creationTimestamp")
    @XmlElement(name = "creationTimestamp")
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
    private LocalDateTime creationTimestamp;
    
    // Default constructor
    public Payment() {
        this.transactionId = UUID.randomUUID().toString();
        this.creationTimestamp = LocalDateTime.now();
    }
    
    // Constructor with all fields
    public Payment(String transactionId, String payerName, String payerBank, String payerCountryCode,
                   String payerAccount, String payeeName, String payeeBank, String payeeCountryCode,
                   String payeeAccount, String paymentInstruction, LocalDate executionDate,
                   BigDecimal amount, String currency, LocalDateTime creationTimestamp) {
        this.transactionId = transactionId;
        this.payerName = payerName;
        this.payerBank = payerBank;
        this.payerCountryCode = payerCountryCode;
        this.payerAccount = payerAccount;
        this.payeeName = payeeName;
        this.payeeBank = payeeBank;
        this.payeeCountryCode = payeeCountryCode;
        this.payeeAccount = payeeAccount;
        this.paymentInstruction = paymentInstruction;
        this.executionDate = executionDate;
        this.amount = amount;
        this.currency = currency;
        this.creationTimestamp = creationTimestamp;
    }
    
    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getPayerName() {
        return payerName;
    }
    
    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }
    
    public String getPayerBank() {
        return payerBank;
    }
    
    public void setPayerBank(String payerBank) {
        this.payerBank = payerBank;
    }
    
    public String getPayerCountryCode() {
        return payerCountryCode;
    }
    
    public void setPayerCountryCode(String payerCountryCode) {
        this.payerCountryCode = payerCountryCode;
    }
    
    public String getPayerAccount() {
        return payerAccount;
    }
    
    public void setPayerAccount(String payerAccount) {
        this.payerAccount = payerAccount;
    }
    
    public String getPayeeName() {
        return payeeName;
    }
    
    public void setPayeeName(String payeeName) {
        this.payeeName = payeeName;
    }
    
    public String getPayeeBank() {
        return payeeBank;
    }
    
    public void setPayeeBank(String payeeBank) {
        this.payeeBank = payeeBank;
    }
    
    public String getPayeeCountryCode() {
        return payeeCountryCode;
    }
    
    public void setPayeeCountryCode(String payeeCountryCode) {
        this.payeeCountryCode = payeeCountryCode;
    }
    
    public String getPayeeAccount() {
        return payeeAccount;
    }
    
    public void setPayeeAccount(String payeeAccount) {
        this.payeeAccount = payeeAccount;
    }
    
    public String getPaymentInstruction() {
        return paymentInstruction;
    }
    
    public void setPaymentInstruction(String paymentInstruction) {
        this.paymentInstruction = paymentInstruction;
    }
    
    public LocalDate getExecutionDate() {
        return executionDate;
    }
    
    public void setExecutionDate(LocalDate executionDate) {
        this.executionDate = executionDate;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public LocalDateTime getCreationTimestamp() {
        return creationTimestamp;
    }
    
    public void setCreationTimestamp(LocalDateTime creationTimestamp) {
        this.creationTimestamp = creationTimestamp;
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "transactionId='" + transactionId + '\'' +
                ", payerName='" + payerName + '\'' +
                ", payerBank='" + payerBank + '\'' +
                ", payerCountryCode='" + payerCountryCode + '\'' +
                ", payeeName='" + payeeName + '\'' +
                ", payeeBank='" + payeeBank + '\'' +
                ", payeeCountryCode='" + payeeCountryCode + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                '}';
    }
} 