package com.dispatchcore.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Minimal liveness endpoint for Milestone 1.
 *
 * This is the one deliberate exception to "zero business logic in Milestone 1" —
 * it exists purely to prove the application boots and responds, and to give
 * Docker Compose / manual verification something concrete to check against.
 *
 * Lives in its own top-level `health` package rather than inside `config`,
 * since it is a controller (HTTP-facing), not configuration.
 */
@RestController
public class HealthController {

    @GetMapping("/api/v1/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "dispatchcore-backend",
                "timestamp", Instant.now().toString()
        );
    }
}
