package com.dispatchcore.auth.dto;

import com.dispatchcore.user.entity.Role;

/**
 * Minimal, safe-to-expose user summary. Never includes passwordHash — this
 * is exactly the class of accidental leak the DTO pattern (ADR-014) exists
 * to prevent by never serializing the User entity directly.
 */
public record UserSummary(
        Long id,
        String name,
        String email,
        Role role
) {
}
