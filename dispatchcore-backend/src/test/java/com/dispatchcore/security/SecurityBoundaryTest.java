package com.dispatchcore.security;

import com.dispatchcore.auth.dto.AuthResponse;
import com.dispatchcore.auth.dto.RegisterRequest;
import com.dispatchcore.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proves the security boundary itself works end to end, independent of any
 * one module's business logic:
 *   - public endpoints stay public (health, auth)
 *   - unauthenticated requests to anything else are rejected (401)
 *   - a valid JWT is accepted (proven by getting PAST authentication to a
 *     404 "no such endpoint" rather than a 401 "not authenticated")
 *
 * This is deliberately the only thing this test proves in Milestone 2 —
 * per-role @PreAuthorize checks on real business endpoints get their own
 * tests inside each module's own milestone, once those endpoints exist.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityBoundaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Test
    void healthEndpointIsPubliclyReachableWithNoToken() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk());
    }

    @Test
    void registerAndLoginEndpointsArePubliclyReachableWithNoToken() throws Exception {
        String body = """
                {"name":"Test User","email":"boundary-test@example.com","password":"password123"}
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void anyOtherEndpointIsRejectedWithoutAToken() throws Exception {
        mockMvc.perform(get("/api/v1/some-future-protected-endpoint"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aValidAccessTokenIsAcceptedAndAuthenticationSucceeds() throws Exception {
        AuthResponse response = authService.register(
                new RegisterRequest("Token Holder", "token-holder@example.com", "password123")
        );

        // No real protected business endpoint exists yet (Milestone 2 has
        // none) — so the meaningful assertion is that a valid token gets
        // PAST the authentication filter (404 "route doesn't exist") rather
        // than being stopped BY it (401 "not authenticated"). Per-role
        // 200/403 checks arrive once Milestone 4+ adds real protected routes.
        mockMvc.perform(get("/api/v1/some-future-protected-endpoint")
                        .header("Authorization", "Bearer " + response.accessToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    void aMalformedTokenIsRejectedJustLikeNoTokenAtAll() throws Exception {
        mockMvc.perform(get("/api/v1/some-future-protected-endpoint")
                        .header("Authorization", "Bearer not-a-real-jwt"))
                .andExpect(status().isUnauthorized());
    }
}
