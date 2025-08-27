package com.oteller.apigateway.config;

import com.oteller.apigateway.security.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil();
    }
}
