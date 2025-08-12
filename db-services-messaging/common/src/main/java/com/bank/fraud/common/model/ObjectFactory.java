package com.bank.fraud.common.model;

import jakarta.xml.bind.annotation.XmlRegistry;

/**
 * Object factory for JAXB classes.
 */
@XmlRegistry
public class ObjectFactory {

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes.
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link Payment}.
     */
    public Payment createPayment() {
        return new Payment();
    }

    /**
     * Create an instance of {@link FraudCheckResult}.
     */
    public FraudCheckResult createFraudCheckResult() {
        return new FraudCheckResult();
    }
} 