package com.openclassrooms.etudiant.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Clé Base64 de 32 octets pour HMAC-SHA256
        String secretBase64 = Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());
        ReflectionTestUtils.setField(jwtService, "secretKey", secretBase64);
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3600000L);

        userDetails = User.withUsername("alice")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
    }

    @Test
    void generateToken_shouldReturnNonEmptyJwt() {
        // Génère un token JWT pour un utilisateur valide
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void extractUsername_shouldReturnSubjectFromToken() {
        // Vérifie l'extraction du login contenu dans le token
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("alice", username);
    }

    @Test
    void isTokenValid_shouldReturnTrueForMatchingUser() {
        // Vérifie qu'un token frais est valide pour l'utilisateur concerné
        String token = jwtService.generateToken(userDetails);

        assertTrue(jwtService.isTokenValid(token, userDetails));
    }
}