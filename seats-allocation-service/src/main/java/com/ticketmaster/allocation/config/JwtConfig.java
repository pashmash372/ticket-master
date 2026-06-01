package com.ticketmaster.allocation.config;

import com.ticketmaster.common.jwt.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    @Bean
    public JwtService jwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-seconds}") long access,
            @Value("${app.jwt.refresh-token-seconds}") long refresh,
            @Value("${app.jwt.issuer}") String issuer) {
        return new JwtService(secret, access, refresh, issuer);
    }
}