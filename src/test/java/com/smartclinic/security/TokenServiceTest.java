package com.smartclinic.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenServiceTest {

    private final TokenService tokenService =
            new TokenService("test-jwt-secret-key-that-is-at-least-32-chars", 60_000);

    @Test
    void generatesAndValidatesToken() {
        String token = tokenService.generateToken("patient@smartclinic.local", "PATIENT");
        assertTrue(tokenService.validateToken(token));
        assertEquals("patient@smartclinic.local", tokenService.getEmail(token));
        assertEquals("PATIENT", tokenService.getRole(token));
    }

    @Test
    void rejectsTamperedToken() {
        String token = tokenService.generateToken("patient@smartclinic.local", "PATIENT");
        assertFalse(tokenService.validateToken(token + "x"));
    }
}
