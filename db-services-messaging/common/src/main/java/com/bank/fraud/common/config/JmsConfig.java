package com.bank.fraud.common.config;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.connection.SingleConnectionFactory;

import jakarta.jms.ConnectionFactory;

/**
 * JMS configuration for ActiveMQ integration.
 */
@Configuration
public class JmsConfig {
    
    @Value("${activemq.broker.url:tcp://localhost:61616}")
    private String brokerUrl;
    
    @Value("${activemq.broker.username:admin}")
    private String username;
    
    @Value("${activemq.broker.password:admin}")
    private String password;
    
    /**
     * Creates ActiveMQ connection factory.
     */
    @Bean
    public ConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
        factory.setBrokerURL(brokerUrl);
        factory.setUserName(username);
        factory.setPassword(password);
        return (ConnectionFactory) factory;
    }
    
    /**
     * Creates JMS component for Camel.
     */
    @Bean
    public JmsComponent jmsComponent(ConnectionFactory connectionFactory) {
        JmsComponent component = new JmsComponent();
        component.setConnectionFactory(connectionFactory);
        return component;
    }
} 