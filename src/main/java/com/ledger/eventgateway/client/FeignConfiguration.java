package com.ledger.eventgateway.client;


import feign.Request;
import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class FeignConfiguration {

    @Value("${feign.client.config.accountClient.connectTimeout:2000}")
    private int connectTimeout;

    @Value("${feign.client.config.accountClient.readTimeout:3000}")
    private int readTimeout;

    @Bean
    public Request.Options options() {
        return new Request.Options(connectTimeout, TimeUnit.MILLISECONDS, readTimeout, TimeUnit.MILLISECONDS, true);
    }

    @Bean
    public RequestInterceptor userAgentInterceptor() {
        return template -> template.header("User-Agent", "event-gateway");
    }
}
