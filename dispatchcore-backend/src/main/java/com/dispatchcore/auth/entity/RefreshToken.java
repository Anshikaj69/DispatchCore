package com.dispatchcore.auth.entity;

import com.dispatchcore.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * Server-side refresh token record (ADR-029).
 *
 * A pure stateless JWT refresh token can't be revoked before its natural
 * expiry. This small table closes that gap — critical because Admin can
 * change a user's role at any time (ADR-030); without revocation, a demoted
 * or promoted user's old token would silently keep working with the old
 * permissions until it naturally expired.
 *
 * Only the hash of the token is stored, never the raw token itself — the
 * same principle as password storage: this table being read (e.g. via a SQL
 * dump) should never itself be enough to impersonate a user.
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RefreshToken() {
        // JPA
    }

    public RefreshToken(User user, String tokenHash, Instant expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.revoked = false;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isValid() {
        return !revoked && expiresAt.isAfter(Instant.now());
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
