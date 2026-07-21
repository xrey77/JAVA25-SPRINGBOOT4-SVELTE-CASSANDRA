package com.java25.apiGateway.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service-signup-route", r -> r
                        .path("/auth/signup")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway-Source", "API-Gateway"))
                        .uri("http://localhost:8080"))
                .route("auth-service-signin-route", r -> r
                        .path("/auth/signin") // Updated to match /auth/v1/signin
                        .filters(f -> f
                                .addRequestHeader("X-Gateway-Source", "API-Gateway"))
                        .uri("http://localhost:8080"))
                .build();
    }
}