package com.dispatchcore.auth.service;

import com.dispatchcore.auth.dto.AuthResponse;
import com.dispatchcore.auth.dto.RegisterRequest;
import com.dispatchcore.auth.dto.UserSummary;
import com.dispatchcore.auth.entity.RefreshToken;
import com.dispatchcore.auth.repository.RefreshTokenRepository;
import com.dispatchcore.exception.DuplicateEmailException;
import com.dispatchcore.exception.InvalidCredentialsException;
import com.dispatchcore.exception.InvalidRefreshTokenException;
import com.dispatchcore.user.entity.Role;
import com.dispatchcore.user.entity.User;
import com.dispatchcore.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/**
 * All business logic for authentication lives here — the Controller stays
 * thin (Coding Principles §15 / ADR-012).
 *
 * Registration always creates a CUSTOMER (PRD §6.1) — there is no role
 * parameter anywhere in this class's public API for that reason.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final long refreshExpiryDays;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            @Value("${jwt.refresh-expiry-days}") long refreshExpiryDays
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.refreshExpiryDays = refreshExpiryDays;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        String hashed = passwordEncoder.encode(request.password());
        User user = new User(request.name(), request.email(), hashed, Role.CUSTOMER);
        userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isActive()) {
            // Deliberately the same generic message as a wrong password —
            // an inactive account shouldn't reveal its existence either.
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        String tokenHash = hash(rawRefreshToken);

        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is invalid"));

        if (!stored.isValid()) {
            throw new InvalidRefreshTokenException("Refresh token has expired or been revoked");
        }

        User user = stored.getUser();

        // Rotate: revoke the used refresh token and issue a brand new pair.
        // This limits the damage window if a refresh token is ever stolen —
        // a leaked, already-used token becomes useless immediately.
        stored.revoke();
        refreshTokenRepository.save(stored);

        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String tokenHash = hash(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(stored -> {
            stored.revoke();
            refreshTokenRepository.save(stored);
        });
        // Deliberately silent if the token isn't found — logging out with an
        // already-invalid token should not be an error from the client's
        // point of view.
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);

        String rawRefreshToken = generateOpaqueToken();
        String tokenHash = hash(rawRefreshToken);
        Instant expiresAt = Instant.now().plusSeconds(refreshExpiryDays * 24 * 60 * 60);

        RefreshToken refreshToken = new RefreshToken(user, tokenHash, expiresAt);
        refreshTokenRepository.save(refreshToken);

        UserSummary summary = new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getRole());
        return AuthResponse.of(accessToken, rawRefreshToken, jwtService.getAccessExpirySeconds(), summary);
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes());
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed available on every JVM — this branch is
            // unreachable in practice, but Java requires the checked exception.
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
