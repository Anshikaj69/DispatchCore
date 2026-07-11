package com.dispatchcore.exception;

import java.time.Instant;

/**
 * Standard error envelope (ADR-037). Success responses are never wrapped —
 * only errors use this shape, consistently across every module going forward.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path);
    }
}
