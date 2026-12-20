package com.cse.sms.security;

import com.cse.sms.entity.Role;
import com.cse.sms.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests signed-token creation, claims, validation, and rejection. */
class JwtServiceTest {

    private static final String SECRET = "test-secret-key-with-at-least-32-characters";

    private final JwtService jwtService = new JwtService(SECRET, 60_000L);

    private CustomUserDetails principal() {
        User user = new User();
        user.setId(7L);
        user.setEmail("admin@example.com");
        user.setPasswordHash("unused-in-this-test");
        user.setRole(Role.ADMIN);
        user.setEnabled(true);
        return new CustomUserDetails(user);
    }

    @Test
    void generatedTokenContainsIdentityClaimsAndExpiry() {
        String token = jwtService.generateToken(principal());

        assertEquals("admin@example.com", jwtService.extractUsername(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
        assertFalse(jwtService.isTokenExpired(token));
    }

    @Test
    void tokenIsValidOnlyForMatchingUser() {
        String token = jwtService.generateToken(principal());

        assertTrue(jwtService.isTokenValid(token, principal()));

        User other = new User();
        other.setId(8L);
        other.setEmail("student@example.com");
        other.setPasswordHash("unused");
        other.setRole(Role.STUDENT);

        assertFalse(jwtService.isTokenValid(token, new CustomUserDetails(other)));
    }

    @Test
    void malformedTokenThrowsJwtException() {
        assertThrows(JwtException.class, () -> jwtService.extractUsername("invalid-token"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expiredService = new JwtService(SECRET, -1_000L);
        String token = expiredService.generateToken(principal());

        assertThrows(ExpiredJwtException.class, () -> expiredService.extractUsername(token));
    }
}
