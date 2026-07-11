package com.dispatchcore;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Milestone 1 smoke test.
 *
 * Asserts the full Spring application context loads successfully against the
 * H2 test profile (see application-test.yml). This is intentionally the only
 * test in Milestone 1 — it exists to prove the scaffolding is sound, not to
 * test business logic (there isn't any yet).
 */
@SpringBootTest
@ActiveProfiles("test")
class DispatchCoreApplicationTests {

    @Test
    void contextLoads() {
        // Intentionally empty: if the context fails to start, this test fails.
    }
}
