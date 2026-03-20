package com.stockmanager.apigateway;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth (user-service)
                .route("user-service", r -> r
                        .path("/api/authenticate/**")
                        .uri("lb://USER-SERVICE"))

                // Stock (produits + fournisseurs)
                .route("stock-service", r -> r
                        .path("/api/products/**", "/api/suppliers/**")  // Plus précis
                        .uri("lb://STOCK-SERVICE"))

                // fallback si rien ne matche
                .route("fallback", r -> r.path("/**")
                        .uri("forward:/fallback"))
                .build();
    }
}
