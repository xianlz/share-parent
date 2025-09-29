package com.share.common.core.config;

import feign.Feign;
import feign.Logger;
import feign.RequestInterceptor;
import feign.slf4j.Slf4jLogger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class FeignConfig {

    @Bean
    public Feign.Builder feignBuilder(List<RequestInterceptor> requestInterceptors) {
        return Feign.builder()
                .requestInterceptors(requestInterceptors)
                .logger(new Slf4jLogger())
                .logLevel(Logger.Level.FULL);
    }
}
