package com.dispatchcore.security;

import com.dispatchcore.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Without this, Spring Security's default behavior on an authentication
 * failure is a bare, bodiless 401 — which would quietly break the "every
 * error response uses the standard envelope" promise (ADR-037). This makes
 * 401s consistent with every other error response in the API, including the
 * ones GlobalExceptionHandler produces for errors raised inside a controller.
 *
 * Uses Spring's own auto-configured ObjectMapper bean (injected), not a bare
 * `new ObjectMapper()` — the auto-configured one already has the JSR-310
 * module registered (via jackson-datatype-jsr310, bundled transitively with
 * spring-boot-starter-web) so java.time.Instant serializes correctly. A
 * hand-rolled ObjectMapper lacks that module and throws
 * InvalidDefinitionException on ErrorResponse.timestamp — exactly the bug
 * this fixed after being caught by SecurityBoundaryTest.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse body = ErrorResponse.of(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                "Authentication is required to access this resource",
                request.getRequestURI()
        );

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
