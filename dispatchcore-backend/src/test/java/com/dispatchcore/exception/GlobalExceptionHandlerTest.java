package com.dispatchcore.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regression test for a bug originally found by real, manual testing (not
 * caught by static review): malformed JSON returning 500 instead of 400.
 * A broken request body is a client mistake, not a server error, and must
 * stay that way as the exception handler grows with future modules.
 *
 * (The equivalent regression for unmatched routes — NoHandlerFoundException
 * returning 500 instead of 404 — is already covered by
 * SecurityBoundaryTest.aValidAccessTokenIsAcceptedAndAuthenticationSucceeds,
 * which needs a valid token to reach real routing in the first place; no
 * need to duplicate that scenario here.)
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void malformedJsonBodyReturns400NotServerError() throws Exception {
        String brokenJson = "{\"name\":\"Alice\", this is not valid json at all }";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brokenJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"));
    }

    @Test
    void emptyBodyOnAJsonEndpointReturns400NotServerError() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }
}
