package com.dispatchcore.auth.service;

import com.dispatchcore.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Issues and validates short-lived JWT access tokens (ADR-006, ADR-029).
 *
 * Only the access token is a JWT. The refresh token is a separate opaque
 * random value tracked in the refresh_tokens table (see RefreshToken entity)
 * — that's what makes refresh-token revocation possible, which a pure JWT
 * can't support on its own.
 *
 * The signing algorithm is pinned explicitly to HS256, rather than letting
 * signWith(key) auto-select HS256/384/512 based on the secret's byte length.
 * Auto-selection means two different-length secrets can end up signing with
 * two different algorithms — which turns a same-algorithm signature mismatch
 * (a clean SignatureException) into a cross-algorithm key-size mismatch
 * (a confusing WeakKeyException) whenever verification uses a different
 * secret than signing did. Pinning HS256 everywhere makes behavior
 * deterministic for any secret that meets the documented minimum (32 bytes /
 * 256 bits) — exactly HS256's real requirement, no more.
 */
@Service
public class JwtService {

    private static final MacAlgorithm ALGORITHM = Jwts.SIG.HS256;

    private final SecretKey signingKey;
    private final long accessExpiryMinutes;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiry-minutes}") long accessExpiryMinutes
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "jwt.secret is not set. Set the JWT_SECRET environment variable before starting the application."
            );
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "jwt.secret must be at least 32 bytes (256 bits) for HS256. Current length: "
                            + keyBytes.length + " bytes. Generate a real secret, e.g.: openssl rand -base64 48"
            );
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpiryMinutes = accessExpiryMinutes;
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(accessExpiryMinutes * 60);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey, ALGORITHM)
                .compact();
    }

    public long getAccessExpirySeconds() {
        return accessExpiryMinutes * 60;
    }

    /**
     * Parses and validates a token's signature/expiry, returning its claims.
     * Throws an unchecked JJWT exception (e.g. ExpiredJwtException,
     * SignatureException) on failure — caught by JwtAuthFilter, never
     * propagated to the client with internal detail.
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }
}
