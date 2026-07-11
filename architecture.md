# architecture.md

Living architecture summary. Full detail lives in `docs/TAD.md` (source of truth) — this file is a shorter, current-state companion that's updated every milestone per the AI Development Guide (§9).

## Current Architecture

Modular Monolith. Single Spring Boot deployable, package-by-feature internally (ADR-036). React SPA as a separate client, served by its own nginx container. MySQL as the single relational store. No microservices, no message broker, no cache layer (all explicitly Future Scope — ADR-002, ADR-028).

## Module Relationships

As of Milestone 2: `auth` and `user` modules have real code. `auth` depends on `user` (to look up/create `User` rows) and never the reverse — `user` has no knowledge of tokens or sessions. `security` (cross-cutting infra, not a feature module) depends on both `auth` (JwtService) and `user` (indirectly, via CustomUserDetailsService → UserRepository).

Cross-module rule (unchanged from TAD §4): a module's Service may call another module's Service interface; it may never reach into another module's Repository or Entity directly. `AuthService` calls `UserRepository` directly rather than through a `UserService` — this is a deliberate, narrow exception: `user` has no Service layer yet (it's not needed until Milestone 4's role-management logic exists), so there's no Service interface to call yet. This will be tightened once Milestone 4 introduces `UserService`.

## Package Structure

```
com.dispatchcore
├── DispatchCoreApplication.java
├── config/          # OpenApiConfig (Milestone 1). CorsConfig folded into security/SecurityConfig instead — see note below. WebConfig, MailConfig, AsyncConfig arrive later.
├── health/          # HealthController (Milestone 1 only — not a long-term feature module)
├── security/        # SecurityConfig, JwtAuthFilter, JwtAuthenticationEntryPoint, CustomUserDetailsService (Milestone 2)
├── exception/       # GlobalExceptionHandler, ErrorResponse, DuplicateEmailException, InvalidCredentialsException, InvalidRefreshTokenException (Milestone 2)
├── validation/      # empty — as needed per module
├── util/            # empty — as needed per module
├── auth/            # controller/ dto/ entity/ repository/ service/ (Milestone 2 — AuthController, AuthService, JwtService, RefreshToken)
├── user/             # entity/ repository/ (Milestone 2 — User, Role; controller/service/mapper arrive Milestone 4)
├── product/           # empty — Milestone 5
├── inventory/           # empty — Milestone 7
├── order/                # empty — Milestone 9
├── fulfillment/            # empty — Milestone 11
├── shipment/                # empty — Milestone 12
├── returns/                   # empty — Milestone 13
├── notification/                # empty — Milestone 14
├── audit/                         # empty — Milestone 15
└── dashboard/                       # empty — Milestone 16
```

> **Note on CORS:** the TAD originally implied a standalone `CorsConfig` class. In practice, CORS and Spring Security are configured together inside `SecurityConfig` (`http.cors(...)` + a `CorsConfigurationSource` bean) — this is the idiomatic Spring Security pattern and avoids two competing/overlapping CORS configurations. Documented here since it's a small, deliberate deviation from the literal `config/CorsConfig` naming implied earlier, not an oversight.

## Dependency Flow

`Controller → Service → Repository → Database`, one direction only, within each feature module. No entities exposed over the API (DTOs only, per ADR-014) — not yet applicable since no entities exist yet.

## Entity Relationships

```
User (1) ──── (many) RefreshToken
```

`User.role` is a single enum column (`Role`) — no join table, one role per account (ADR-030). `RefreshToken` stores only a SHA-256 hash of the token, never the raw value, and tracks `revoked`/`expiresAt` for server-side revocation (ADR-029).

## API Summary

| Endpoint | Method | Access | Status |
|---|---|---|---|
| `/api/v1/health` | GET | Public | ✅ implemented (Milestone 1) |
| `/api/v1/auth/register` | POST | Public | ✅ implemented (Milestone 2) — always creates a CUSTOMER |
| `/api/v1/auth/login` | POST | Public | ✅ implemented (Milestone 2) |
| `/api/v1/auth/refresh` | POST | Public (valid refresh token required) | ✅ implemented (Milestone 2) — rotates the token |
| `/api/v1/auth/logout` | POST | Public (valid refresh token required) | ✅ implemented (Milestone 2) — revokes the token |
| Everything else | — | Authenticated by default | Pending — see `docs/TAD.md` §9 for the full target API surface |

## Current Design Decisions (this milestone)

- **CORS resolved.** Configured inside `SecurityConfig` (not a standalone `CorsConfig`) — see the package-structure note above.
- **AuthService calls `UserRepository` directly**, not through a `UserService` — `user` has no Service layer yet (arrives Milestone 4). Narrow, temporary, documented exception to the "modules only talk through services" rule.
- **`AuthenticationManager` bean deliberately not created.** `AuthService` performs its own BCrypt comparison directly rather than routing through Spring Security's `AuthenticationManager.authenticate()` — simpler for this project's needs, and avoids an unused bean that looks wired up but isn't.
- **401 responses use the standard error envelope** via a custom `JwtAuthenticationEntryPoint`, keeping them consistent with every other error response (ADR-037), rather than Spring Security's default bare/empty 401 body.
- **Refresh tokens rotate on use** — each `/auth/refresh` call revokes the token it was given and issues a brand new pair, limiting the damage window if a refresh token is ever leaked.
