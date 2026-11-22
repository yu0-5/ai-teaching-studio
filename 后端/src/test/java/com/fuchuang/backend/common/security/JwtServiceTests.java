package com.fuchuang.backend.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.fuchuang.backend.common.config.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtServiceTests {

    @Test
    void shouldSupportPlainTextSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-secret-key-test-secret-key-test-secret-key-1234567890");
        properties.setExpirationMinutes(60);

        JwtService jwtService = new JwtService(properties);
        UserDetails userDetails = User.withUsername("teacher@example.com")
            .password("password")
            .authorities("ROLE_USER")
            .build();

        String token = jwtService.generateToken(42L, userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo("teacher@example.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }
}
