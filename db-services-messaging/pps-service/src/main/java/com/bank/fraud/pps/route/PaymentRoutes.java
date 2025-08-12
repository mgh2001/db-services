package com.bank.fraud.pps.route;

import com.bank.fraud.common.model.FraudCheckResult;
import com.bank.fraud.pps.service.PaymentService;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Camel routes for Payment Processing System.
 */
@Component
public class PaymentRoutes extends RouteBuilder {

    private static final Logger logger = LoggerFactory.getLogger(PaymentRoutes.class);

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private JacksonDataFormat fraudCheckResultDataFormat;

    @Value("${pps.broker.response.endpoint:jms:queue:bs.pps.queue}")
    private String brokerResponseEndpoint;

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

        // Route: Receive fraud check response from BS
        from(brokerResponseEndpoint)
            .routeId("pps-response-route")
            .log("Received fraud check response from BS: ${body}")
            .doTry()
                .unmarshal(fraudCheckResultDataFormat)
                .log("Unmarshaled JSON response: ${body}")
            .doCatch(Exception.class)
                .log("Error unmarshaling JSON response: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to unmarshal JSON response"))
            .end()
            .doTry()
                .process(exchange -> {
                    FraudCheckResult result = exchange.getIn().getBody(FraudCheckResult.class);
                    logger.info("Processing fraud check response: {} - Approved: {}", 
                               result.getTransactionId(), result.isApproved());
                    
                    // Handle the response in the payment service
                    paymentService.handleFraudCheckResponse(result);
                })
            .doCatch(Exception.class)
                .log("Error processing fraud check response: ${exception.message}")
                .log("Error details: ${exception.stacktrace}")
                .throwException(new RuntimeException("Failed to process fraud check response"))
            .end();
    }
} 