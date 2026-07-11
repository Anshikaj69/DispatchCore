package com.dispatchcore.auth.service;

import com.dispatchcore.user.entity.Role;
import com.dispatchcore.user.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pure unit test — no Spring context needed, JwtService takes its
 * dependencies as plain constructor arguments.
 */
class JwtServiceTest {

    private static final String TEST_SECRET =
            "test-secret-key-at-least-32-bytes-long-for-hmac-sha";

    @Test
    void generatesATokenThatRoundTripsBackToTheSameEmailAndRole() {
        JwtService jwtService = new JwtService(TEST_SECRET, 30);
        User user = new User("Test Customer", "customer@example.com", "hashedpw", Role.CUSTOMER);

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractEmail(token)).isEqualTo("customer@example.com");
        assertThat(jwtService.extractRole(token)).isEqualTo("CUSTOMER");
    }

    @Test
    void rejectsATokenSignedWithADifferentSecret() {
        JwtService signer = new JwtService(TEST_SECRET, 30);
        JwtService verifier = new JwtService("a-completely-different-secret-value-32bytes", 30);
        User user = new User("Test Admin", "admin@example.com", "hashedpw", Role.ADMIN);

        String token = signer.generateAccessToken(user);

        assertThatThrownBy(() -> verifier.parseClaims(token))
                .isInstanceOf(io.jsonwebtoken.security.SignatureException.class);
    }

    @Test
    void rejectsAnAlreadyExpiredToken() {
        // Negative expiry — token is already expired the instant it's issued.
        JwtService jwtService = new JwtService(TEST_SECRET, -1);
        User user = new User("Test Manager", "manager@example.com", "hashedpw", Role.WAREHOUSE_MANAGER);

        String token = jwtService.generateAccessToken(user);

        assertThatThrownBy(() -> jwtService.parseClaims(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void refusesToConstructWithABlankSecret() {
        assertThatThrownBy(() -> new JwtService("", 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }
}
