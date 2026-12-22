# BACKEND_SPEC: Driving Course Website

## 0. Instructions for the AI

You are a backend developer. Build the backend described in this document.

1. **Read the frontend source first** (if it is in the workspace). List its screens, forms, mocked data and the endpoints it calls. If the frontend differs from this document, report it and ask before changing anything.
2. Work through the **phases** in section 10 one at a time. After each phase, run the build and tests, report the results, then wait for approval.
3. Do not add features outside the scope. Ask when something is unclear.
4. Never hardcode or commit secrets. All secrets come from environment variables.
5. Never edit a migration that has already run. Add a new migration instead.

## 1. Tech stack (required)

- Java 17, Spring Boot 4.1.x, Maven (with Maven Wrapper), YAML configuration
- PostgreSQL 17, Flyway, Spring Data JPA
- Redis 7
- Spring Security with JWT
- Docker and Docker Compose for local development
- Production: Render (backend, Docker runtime), Supabase (PostgreSQL), Redis Cloud

Generate the project with Spring Initializr to get the correct Boot 4 starter names. Required components: Web MVC, Data JPA, PostgreSQL Driver, Flyway (plus `flyway-database-postgresql`), Data Redis, Security, OAuth2 Resource Server, Validation, Actuator, Lombok, Testcontainers. Note that Boot 4 uses Jackson 3.

## 2. Scope

Initial assumptions, to be checked against the frontend:

- **Visitors (no login):** view courses, class schedules and news; submit a course registration.
- **Admins:** log in; manage courses, classes, registrations and news.
- **Out of scope for now:** student accounts, online payment, file upload.

## 3. Code structure

A single application, packaged by feature:

```
src/main/java/<base-package>/
  common/      config, security, exception, response
  auth/
  course/
  schedule/
  enrollment/
  news/
```

Each feature contains `controller`, `service`, `repository`, `entity`, `dto`.

- Controllers hold no business logic and never return entities.
- DTOs are `record`s, validated with Bean Validation.
- Transactions belong in the service layer.

## 4. Database

Every table has `id` (UUID), `created_at`, `updated_at` (`timestamptz`). Money is `numeric(12,0)` in VND.

| Table | Main columns |
|---|---|
| `users` | email (unique), password_hash, full_name, role (`ADMIN`), active |
| `courses` | slug (unique), name, license_class, description, tuition_fee, duration_text, published |
| `class_sessions` | course_id (FK), start_date, location, capacity, enrolled_count, status (`OPEN`, `CLOSED`) |
| `enrollments` | course_id (FK), class_session_id (FK, nullable), full_name, phone, email (nullable), note, status (`NEW`, `CONTACTED`, `CONFIRMED`, `CANCELLED`) |
| `posts` | slug (unique), title, summary, content, published_at |

Constraints:

- `CHECK (enrolled_count >= 0 AND enrolled_count <= capacity)`
- Unique index on `(course_id, phone)` where `status <> 'CANCELLED'`
- Enable Row Level Security on every table in the `public` schema and create no public policies. This includes `flyway_schema_history`, which must be handled in a separate step after the first migration. The backend connects with the role that owns the tables.

A seat is taken only when an admin moves a registration to `CONFIRMED`, using an atomic update:

```sql
UPDATE class_sessions SET enrolled_count = enrolled_count + 1
WHERE id = ? AND status = 'OPEN' AND enrolled_count < capacity;
```

If no row is updated, return `409`. Cancelling a `CONFIRMED` registration releases the seat in the same transaction. A registration cannot be confirmed twice.

## 5. API

Prefix `/api/v1`. Lists are paginated (`page`, `size` up to 100).

| Method | Path | Access |
|---|---|---|
| GET | `/courses`, `/courses/{slug}` | Public |
| GET | `/class-sessions?courseId=` | Public |
| GET | `/posts`, `/posts/{slug}` | Public |
| POST | `/enrollments` | Public, rate limited |
| POST | `/auth/login`, `/auth/refresh`, `/auth/logout` | Public |
| GET, POST, PUT, DELETE | `/admin/courses`, `/admin/class-sessions`, `/admin/posts` | ADMIN |
| GET | `/admin/enrollments?status=` | ADMIN |
| PATCH | `/admin/enrollments/{id}/status` | ADMIN |

Return errors as `ProblemDetail` (RFC 9457), with per-field errors for validation failures. Never expose stack traces.

## 6. Redis

| Purpose | Key | TTL |
|---|---|---|
| Cache for courses, schedules, news | `cache:<name>:<params>` | 10 minutes |
| Refresh token (store the hash) | `refresh:<hash>` | 7 days |
| Registration rate limit | `rate:enroll:<ip>` | 5 requests / 10 minutes |
| Login rate limit | `rate:login:<ip>` | 10 requests / 15 minutes |

Evict the cache when an admin changes data. Every key must have a TTL. If Redis fails, read APIs must still serve data from the database.

## 7. Security

- Hash passwords with BCrypt. Access tokens last 15 minutes. Rotate the refresh token on every use.
- Create the first admin from `ADMIN_EMAIL` and `ADMIN_PASSWORD` when the `users` table is empty.
- CORS allows only the origins in `CORS_ALLOWED_ORIGINS`.
- Never log passwords, tokens or phone numbers.
- Expose only `/actuator/health` from Actuator.
- Resolve the client IP correctly behind a proxy; do not blindly trust `X-Forwarded-For`.

## 8. Configuration and environment variables

`application.yml` holds shared configuration with local defaults (except secrets). Required: `ddl-auto: validate`, `open-in-view: false`, Hikari `maximum-pool-size: 5`, `server.port: ${PORT:8080}`.

| Variable | Notes |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Production: Supabase **Session pooler**, port 5432, `sslmode=require` |
| `REDIS_URL` | Use `rediss://` if TLS is enabled on Redis Cloud |
| `JWT_SECRET` | At least 32 bytes |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Creates the first admin |
| `CORS_ALLOWED_ORIGINS` | Frontend domain |

## 9. Docker and deployment

- `docker-compose.yml`: `postgres:17` and `redis:7-alpine`, with healthchecks and a volume for Postgres.
- Multi-stage `Dockerfile`: build with Maven and JDK 17, run on JRE 17 as a non-root user, with `-XX:MaxRAMPercentage=70`.
- Include `.env.example`, `.dockerignore`, `.gitignore`.
- Render: health check path `/actuator/health`, same region as Supabase and Redis Cloud (Singapore).
- Do not store files on the service's local disk.

## 10. Phases

| # | Work | Done when |
|---|---|---|
| 1 | Project setup, Compose, Dockerfile, first migration | App runs locally, health returns `UP` |
| 2 | Public APIs for courses, schedules, news; local-only sample data; CORS | Frontend shows real data |
| 3 | Course registration, validation, rate limiting | Form submits; duplicates return `409`; exceeding the limit returns `429` |
| 4 | Auth and admin APIs | Authorization tests pass; concurrent confirmations never exceed capacity |
| 5 | Caching, README, deployment guide | `./mvnw verify` passes and a trial deployment succeeds |

Test with JUnit 5 and Testcontainers (PostgreSQL, Redis).
