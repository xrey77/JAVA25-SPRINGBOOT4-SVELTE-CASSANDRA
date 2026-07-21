package com.java25.apiGateway.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RequestLoggingFilter implements GlobalFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        logger.info("Incoming request path: {}", exchange.getRequest().getPath());
        
        // Continue down the filter chain and execute logic on response return
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            logger.info("Response status code sent: {}", exchange.getResponse().getStatusCode());
        }));
    }
}