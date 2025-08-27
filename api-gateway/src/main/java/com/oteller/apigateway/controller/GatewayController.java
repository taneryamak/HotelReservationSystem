package com.oteller.apigateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class GatewayController {

    @Value("${spring.application.name}")
    private String applicationName;

    @GetMapping("/")
    public Mono<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", applicationName);
        response.put("message", "Hotel Reservation System API Gateway");
        response.put("timestamp", LocalDateTime.now());
        response.put("version", "1.0.0");
        response.put("status", "UP");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("health", "/actuator/health");
        endpoints.put("gateway-routes", "/actuator/gateway/routes");
        endpoints.put("eureka-dashboard", "/eureka/web");
        endpoints.put("auth", "/api/auth/*");
        endpoints.put("hotels", "/api/hotels/*");
        endpoints.put("reservations", "/api/reservations/*");
        endpoints.put("notifications", "/api/notifications/*");
        
        response.put("available_endpoints", endpoints);
        
        return Mono.just(response);
    }

    @GetMapping("/info")
    public Mono<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", applicationName);
        info.put("description", "API Gateway for Hotel Reservation System");
        info.put("version", "1.0.0");
        info.put("timestamp", LocalDateTime.now());
        
        Map<String, String> services = new HashMap<>();
        services.put("eureka-server", "http://localhost:8761");
        services.put("auth-service", "lb://auth-service");
        services.put("hotel-service", "lb://hotel-service");
        services.put("reservation-service", "lb://reservation-service");
        services.put("notification-service", "lb://notification-service");
        
        info.put("registered_services", services);
        
        return Mono.just(info);
    }
}
