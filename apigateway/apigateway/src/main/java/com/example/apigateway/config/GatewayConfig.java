package com.example.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // Auth Service (public)
                .route("auth-service", r -> r.path("/auth/**")
                        .uri("lb://AUTH-SERVICE"))

                // Customer Service (JWT protected)
                .route("customer-service", r -> r.path("/api/customer/**")
                        .uri("lb://CUSTOMER-SERVICE"))

                // Account Service (JWT protected)
                .route("account-service", r -> r.path("/api/accounts/**")
                        .uri("lb://ACCOUNT-SERVICE"))

                // Transaction Service (JWT protected)
                .route("transaction-service", r -> r.path("/transactions/**")
                        .uri("lb://TRANSACTION-SERVICE"))

                .build();
    }
}
