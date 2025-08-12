package com.bank.fraud.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.time.LocalDateTime;

/**
 * Fraud check result model representing the response from fraud check system.
 */
@XmlRootElement(name = "fraudCheckResult")
@XmlAccessorType(XmlAccessType.FIELD)
public class FraudCheckResult {
    
    @JsonProperty("transactionId")
    @XmlElement(name = "transactionId")
    private String transactionId;
    
    @JsonProperty("approved")
    @XmlElement(name = "approved")
    private boolean approved;
    
    @JsonProperty("message")
    @XmlElement(name = "message")
    private String message;
    
    @JsonProperty("checkTimestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @XmlElement(name = "checkTimestamp")
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
    private LocalDateTime checkTimestamp;
    
    @JsonProperty("reason")
    @XmlElement(name = "reason")
    private String reason;
    
    // Default constructor
    public FraudCheckResult() {
        this.checkTimestamp = LocalDateTime.now();
    }
    
    // Constructor with all fields
    public FraudCheckResult(String transactionId, boolean approved, String message, 
                           LocalDateTime checkTimestamp, String reason) {
        this.transactionId = transactionId;
        this.approved = approved;
        this.message = message;
        this.checkTimestamp = checkTimestamp;
        this.reason = reason;
    }
    
    // Static factory methods for common results
    public static FraudCheckResult approved(String transactionId) {
        return new FraudCheckResult(transactionId, true, "Nothing found, all okay", 
                                   LocalDateTime.now(), null);
    }
    
    public static FraudCheckResult rejected(String transactionId, String reason) {
        return new FraudCheckResult(transactionId, false, "Suspicious payment", 
                                   LocalDateTime.now(), reason);
    }
    
    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public boolean isApproved() {
        return approved;
    }
    
    public void setApproved(boolean approved) {
        this.approved = approved;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getCheckTimestamp() {
        return checkTimestamp;
    }
    
    public void setCheckTimestamp(LocalDateTime checkTimestamp) {
        this.checkTimestamp = checkTimestamp;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    @Override
    public String toString() {
        return "FraudCheckResult{" +
                "transactionId='" + transactionId + '\'' +
                ", approved=" + approved +
                ", message='" + message + '\'' +
                ", checkTimestamp=" + checkTimestamp +
                ", reason='" + reason + '\'' +
                '}';
    }
} 