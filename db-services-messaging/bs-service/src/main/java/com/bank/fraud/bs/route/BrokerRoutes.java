package com.bank.fraud.bs.route;

import com.bank.fraud.common.model.Payment;
import com.bank.fraud.common.model.FraudCheckResult;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Camel routes for Broker System message processing.
 */
@Component
public class BrokerRoutes extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(BrokerRoutes.class);
    
    @Autowired
    private JacksonDataFormat jsonDataFormat;
    
    @Value("${bs.pps.input.queue:jms:queue:pps.bs.queue}")
    private String ppsInputQueue;
    
    @Value("${bs.fcs.output.queue:jms:queue:bs.fcs.queue}")
    private String fcsOutputQueue;
    
    @Value("${bs.fcs.input.queue:jms:queue:fcs.bs.queue}")
    private String fcsInputQueue;
    
    @Value("${bs.pps.output.queue:jms:queue:bs.pps.queue}")
    private String ppsOutputQueue;
    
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
        
        // Route 1: Receive payment from PPS (JSON) and send to FCS (XML)
        from(ppsInputQueue)
            .routeId("pps-to-fcs-route")
            .log("Received payment from PPS: ${body}")
            .log("Message body type: ${body.class.name}")
            .log("Headers: ${headers}")
            .doTry()
                .unmarshal(jsonDataFormat)
                .log("Unmarshaled JSON payment: ${body}")
            .doCatch(Exception.class)
                .log("Error unmarshaling JSON: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to unmarshal JSON"))
            .end()
            .log("About to process payment")
            .doTry()
                .process(exchange -> {
                    Payment payment = exchange.getIn().getBody(Payment.class);
                    logger.info("Processing payment from PPS: {}", payment.getTransactionId());
                    
                    // Store transaction ID in header for correlation
                    exchange.getIn().setHeader("TransactionId", payment.getTransactionId());
                })
            .doCatch(Exception.class)
                .log("Error in process step: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed in process step"))
            .end()
            .log("About to marshal to XML")
            .marshal().jaxb()
            .log("Marshaled XML payment: ${body}")
            .log("About to send to FCS")
            .to(fcsOutputQueue)
            .log("Sent payment to FCS: ${header.TransactionId}");
        
        // Route 2: Receive fraud check result from FCS (XML) and send to PPS (JSON)
        from(fcsInputQueue)
            .routeId("fcs-to-pps-route")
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
                })
            .doCatch(Exception.class)
                .log("Error in process step: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed in process step"))
            .end()
            .doTry()
                .marshal(jsonDataFormat)
                .log("Marshaled JSON result: ${body}")
            .doCatch(Exception.class)
                .log("Error marshaling JSON: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to marshal JSON"))
            .end()
            .to(ppsOutputQueue)
            .log("Sent fraud check result to PPS: ${body}");
    }
} 