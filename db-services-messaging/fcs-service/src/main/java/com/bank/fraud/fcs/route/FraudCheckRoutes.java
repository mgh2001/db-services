package com.bank.fraud.fcs.route;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.common.service.BlacklistService;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.converter.jaxb.JaxbDataFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Camel routes for Fraud Check System message processing.
 */
@Component
public class FraudCheckRoutes extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(FraudCheckRoutes.class);
    
    @Autowired
    private BlacklistService blacklistService;
    
    @Value("${fcs.bs.input.queue:jms:queue:bs.fcs.queue}")
    private String bsInputQueue;
    
    @Value("${fcs.bs.output.queue:jms:queue:fcs.bs.queue}")
    private String bsOutputQueue;
    
    @Override
    public void configure() throws Exception {
        
        // Error handling - must be defined before any routes
        errorHandler(deadLetterChannel("jms:queue:error.queue")
            .maximumRedeliveries(3)
            .redeliveryDelay(1000)
            .backOffMultiplier(2)
            .useExponentialBackOff()
            .logRetryAttempted(true)
            .logExhausted(true));
        
        // Route: Receive payment from BS (XML), perform fraud check, and send result back
        from(bsInputQueue)
            .routeId("fraud-check-route")
            .log("Received payment for fraud check: ${body}")
            .doTry()
                .unmarshal().jaxb("com.bank.fraud.common.model")
                .log("Unmarshaled XML payment: ${body}")
            .doCatch(Exception.class)
                .log("Error unmarshaling XML: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to unmarshal XML"))
            .end()
            .process(exchange -> {
                Payment payment = exchange.getIn().getBody(Payment.class);
                logger.info("Performing fraud check for payment: {}", payment.getTransactionId());
                
                // Perform fraud check using blacklist service
                FraudCheckResult result = blacklistService.checkPayment(payment);
                
                logger.info("Fraud check completed for payment: {} - Approved: {}", 
                           payment.getTransactionId(), result.isApproved());
                
                // Set the result in the exchange
                exchange.getIn().setBody(result);
            })
            .marshal().jaxb("com.bank.fraud.common.model")
            .log("Marshaled XML result: ${body}")
            .to(bsOutputQueue)
            .log("Sent fraud check result to BS: ${body}");
    }
} 