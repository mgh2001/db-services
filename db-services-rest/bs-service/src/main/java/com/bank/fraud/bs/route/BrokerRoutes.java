package com.bank.fraud.bs.route;

import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.bs.service.BrokerService;
import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Camel routes for Broker System hybrid message processing.
 * Handles REST API calls from PPS and internal messaging with FCS.
 */
@Component
public class BrokerRoutes extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(BrokerRoutes.class);
    
    @Autowired
    private BrokerService brokerService;
    
    @Value("${bs.fcs.input.queue:jms:queue:fcs.bs.queue}")
    private String fcsInputQueue;
    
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
        
        // Route 1: Receive fraud check result from FCS (XML) and handle response
        from(fcsInputQueue)
            .routeId("fcs-response-route")
            .log("Received fraud check result from FCS: ${body}")
            .doTry()
                .unmarshal().jaxb("com.bank.fraud.common.model")
                .log("Unmarshaled XML result: ${body}")
            .doCatch(Exception.class)
                .log("Error unmarshaling XML: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to unmarshal XML"))
            .end()
            .doTry()
                .process(exchange -> {
                    FraudCheckResult result = exchange.getIn().getBody(FraudCheckResult.class);
                    logger.info("Processing fraud check result: {} - Approved: {}", 
                               result.getTransactionId(), result.isApproved());
                    
                    // Call the service to handle the response
                    brokerService.handleFraudCheckResponse(result);
                })
            .doCatch(Exception.class)
                .log("Error in process step: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed in process step"))
            .end()
            .log("Processed fraud check result: ${body}");
        

    }
} 