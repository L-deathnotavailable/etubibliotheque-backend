package com.openclassrooms.etudiant.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-with-at-least-32-characters";

    @Test
    void generateTokenCreatesSignedTokenForUser() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000);
        UserDetails user = User.withUsername("login")
                .password("password")
                .authorities("USER")
                .build();

        String token = jwtService.generateToken(user);

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
        assertThat(claims.getSubject()).isEqualTo("login");
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }
}
