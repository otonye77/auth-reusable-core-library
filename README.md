# Spring Boot AuthN/AuthZ (Starter + Sample App)

This repository contains a reusable Spring Boot starter that provides JWT-based authentication and role-based authorization, plus a sample application that consumes it.

## Modules

- `core-security-starter`: reusable library (Spring Boot Starter) providing:
  - username/password authentication via `/api/auth/login`
  - BCrypt password hashing (`PasswordEncoder` bean)
  - signed JWT generation and validation (filter)
  - URL-level authorization rules
  - 401/403 exception handling with a common JSON error format
  - logging of authenticated user + endpoint
  - configuration properties (`core.security.jwt.*`)
- `sample-application`: sample app consuming the starter:
  - public health endpoint
  - authenticated endpoint
  - admin-only endpoint
  - minimal JPA-based user store (H2 in-memory) + bootstrap users

## Endpoints (Sample App)

- `GET /api/public/health` (public)
- `POST /api/auth/login` (public)
- `GET /api/user/me` (requires authentication)
- `GET /api/admin/users` (requires `ROLE_ADMIN`)

### Demo Credentials

The sample app seeds two users at startup:

- `user` / `password` (roles: `USER`)
- `admin` / `password` (roles: `USER`, `ADMIN`)

## Configuration

Starter properties are configured in the sample app via:

- `core.security.jwt.secret` (required in real deployments)
- `core.security.jwt.expiry` (e.g. `1h`, `30m`)
- `core.security.jwt.issuer`
- `core.security.jwt.auth-header` (default `Authorization`)
- `core.security.jwt.token-prefix` (default `Bearer `)

The sample app supports overriding the secret via env var:

```bash
export CORE_SECURITY_JWT_SECRET='replace-with-a-long-secret'
```

## Build + Test

From the repo root:

```bash
./mvnw test
```

## Run The Sample App

```bash
./mvnw -pl sample-application spring-boot:run
```

## Try It

Health:

```bash
curl -s http://localhost:8080/api/public/health
```

Login:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"user","password":"password"}' | jq -r .token)
```

Authenticated endpoint:

```bash
curl -s http://localhost:8080/api/user/me -H "Authorization: Bearer $TOKEN"
```

Admin-only endpoint (will be `403` for `user`):

```bash
curl -s http://localhost:8080/api/admin/users -H "Authorization: Bearer $TOKEN"
```

