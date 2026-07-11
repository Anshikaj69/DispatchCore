# DispatchCore

Order Fulfillment & Inventory Management Platform — a backend-focused learning project modeling everything that happens *after* an order is placed: inventory reservation, warehouse fulfillment, shipment, returns, and auditing.




**Auth & RBAC (backend)** complete

Registration (Customer-only), login, JWT access + refresh tokens, BCrypt password hashing, role enum, refresh-token revocation, and the security/CORS wiring.

## Features Completed

- [x] Backend boots and responds on `/api/v1/health`
- [x] Frontend boots and displays a connectivity check against the backend
- [x] Swagger UI reachable
- [x] Docker Compose brings up all three containers (MySQL, backend, frontend)
- [x] H2 test profile wired for automated tests
- [x] Registration (`POST /api/v1/auth/register`) — always creates a CUSTOMER account
- [x] Login (`POST /api/v1/auth/login`) — JWT access + refresh token pair
- [x] Refresh (`POST /api/v1/auth/refresh`) — rotates the refresh token
- [x] Logout (`POST /api/v1/auth/logout`) — revokes the refresh token
- [x] CORS configured for the frontend origin (`localhost:3000`)
- [x] Every endpoint other than health/auth/Swagger now requires a valid JWT by default

## Folder Structure

```
dispatchcore/
├── dispatchcore-backend/     # Spring Boot API (package-by-feature — see architecture.md)
├── dispatchcore-frontend/    # React (Vite) SPA
├── docker-compose.yml
├── .env.example
└── 
```

## Installation

**Prerequisites:** Java 21, Node 20+, Maven 3.9+, Docker Desktop.

```bash
git clone <this-repo>
cd dispatchcore
cp .env.example .env
docker compose up --build
```

## Environment Variables

See `.env.example` for the full list (database, JWT, SMTP, frontend API base URL). Never commit a real `.env` file.

## Running Instructions

**Recommended (Docker Compose — everything wired together):**
```bash
docker compose up --build
```
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Frontend: http://localhost:3000

**Local (without Docker) — requires a local MySQL instance matching your `.env` values:**
```bash
# backend
cd dispatchcore-backend
mvn spring-boot:run

# frontend (separate terminal)
cd dispatchcore-frontend
npm install
npm run dev
```

## Technologies

Java 21 · Spring Boot 3.3 · Spring Security · JWT (JJWT 0.12) · Spring Data JPA / Hibernate · MySQL 8 · React 18 (Vite) · Axios · React Router · springdoc-openapi (Swagger) · Docker Compose


## Future Work


