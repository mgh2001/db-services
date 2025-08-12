package com.bank.fraud.pps.config;

import com.bank.fraud.common.model.FraudCheckResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * PPS service specific configuration.
 */
@Configuration
public class PpsConfig {
    
    /**
     * Creates Jackson data format for FraudCheckResult JSON serialization/deserialization.
     */
    @Bean
    public JacksonDataFormat fraudCheckResultDataFormat() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        JacksonDataFormat dataFormat = new JacksonDataFormat();
        dataFormat.setObjectMapper(mapper);
        dataFormat.setInclude("NON_NULL");
        dataFormat.setUnmarshalType(FraudCheckResult.class);
        return dataFormat;
    }
} 