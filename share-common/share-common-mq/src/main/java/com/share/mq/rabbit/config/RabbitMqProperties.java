package com.share.mq.rabbit.config;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConditionalOnProperty(name = "share.rabbit.active", havingValue = "true")
@ConfigurationProperties(prefix = "spring.rabbitmq")
@Component
public class RabbitMqProperties {
    private String host;
    private int port;
    private String username;
    private String password;
    private String virtualHost;
    private int connectionTimeout =5000;
    private int requestedHeartbeat =60;
    private String publisherConfirmType;
    private Boolean publisherReturns;
}
