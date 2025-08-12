package com.bank.fraud.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Apache Camel configuration for data formats and routing.
 */
@Configuration
public class CamelConfig {
    
    /**
     * Creates Jackson ObjectMapper with proper configuration for JSON processing.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
    
    /**
     * Creates Jackson data format for JSON serialization/deserialization.
     */
    @Bean
    public JacksonDataFormat jsonDataFormat(ObjectMapper objectMapper) {
        JacksonDataFormat dataFormat = new JacksonDataFormat();
        dataFormat.setObjectMapper(objectMapper);
        dataFormat.setInclude("NON_NULL");
        dataFormat.setUnmarshalType(com.bank.fraud.common.model.Payment.class);
        return dataFormat;
    }
    

    

    
    /**
     * Base route builder for common Camel routes.
     */
    @Bean
    public RouteBuilder baseRouteBuilder() {
        return new RouteBuilder() {
            @Override
            public void configure() throws Exception {
                // Common error handling
                errorHandler(deadLetterChannel("jms:queue:error.queue")
                    .maximumRedeliveries(3)
                    .redeliveryDelay(1000)
                    .backOffMultiplier(2)
                    .useExponentialBackOff());
                
                // Common logging
                interceptFrom()
                    .log("Received message: ${body}")
                    .log("Headers: ${headers}");
                
                interceptSendToEndpoint("jms:*")
                    .log("Sending to JMS: ${body}");
            }
        };
    }
} 