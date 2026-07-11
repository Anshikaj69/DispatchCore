package com.dispatchcore.auth.dto;

/**
 * Returned by /auth/register, /auth/login, and /auth/refresh.
 *
 * Deliberately a flat, unwrapped response (ADR-037 — success responses are
 * never enveloped, only errors are). The frontend reads this directly as
 * `response.data` with no unwrapping step.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UserSummary user
) {
    public static AuthResponse of(String accessToken, String refreshToken, long expiresInSeconds, UserSummary user) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresInSeconds, user);
    }
}
