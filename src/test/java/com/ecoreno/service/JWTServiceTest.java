package com.ecoreno.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import com.ecoreno.configuration.SecurityConfig;

public class JWTServiceTest {

    private JWTService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach 
    void setUp() {
        SecurityConfig securityConfig = new SecurityConfig("dev-jwt-key-only-for-test-123456789");
        JwtEncoder jwtEncoder = securityConfig.jwtEncoder();
        jwtService = new JWTService(jwtEncoder);
        jwtDecoder = securityConfig.jwtDecoder();
    }

    @Test 
    void generateTokenReturnsTokenWithEmailAsSubject() {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken("john@ecoreno.test", "");

        String token = jwtService.generateToken(usernamePasswordAuthenticationToken);
        Jwt tokenDecode = jwtDecoder.decode(token);

        assertThat(tokenDecode.getSubject()).isEqualTo("john@ecoreno.test");
    }

}
