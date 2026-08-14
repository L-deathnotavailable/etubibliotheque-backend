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
        // Vérifie qu'un token généré contient bien l'identité de l'utilisateur et une expiration.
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

    @Test
    void extractUsernameReturnsTokenSubject() {
        // Vérifie que le login peut être relu depuis un token signé par le service.
        JwtService jwtService = new JwtService(SECRET, 3_600_000);
        UserDetails user = User.withUsername("john.doe")
                .password("password")
                .authorities("USER")
                .build();

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("john.doe");
    }

    @Test
    void isTokenValidReturnsTrueForExpectedUser() {
        // Vérifie qu'un token encore valide est accepté pour son propriétaire.
        JwtService jwtService = new JwtService(SECRET, 3_600_000);
        UserDetails user = User.withUsername("john.doe")
                .password("password")
                .authorities("USER")
                .build();

        String token = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }
}
