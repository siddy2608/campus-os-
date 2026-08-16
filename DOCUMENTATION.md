# CampusOS — Full Project Documentation

> **Version:** 0.1.0-SNAPSHOT · **Java:** 25 · **Spring Boot:** 4.1.0 · **Last updated:** 2026-08-16

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Architecture](#3-architecture)
4. [Project Structure](#4-project-structure)
5. [Backend Modules](#5-backend-modules)
   - [Auth Module](#51-auth-module)
   - [Admin Module](#52-admin-module)
   - [Admissions Module](#53-admissions-module)
   - [Common Package](#54-common-package)
   - [Config Package](#55-config-package)
   - [Files Module](#56-files-module)
   - [Health Module](#57-health-module)
   - [Notifications Module](#58-notifications-module)
   - [Reports Module](#59-reports-module)
   - [Stub Modules](#510-stub-modules)
6. [Database Design](#6-database-design)
   - [MySQL Schema](#61-mysql-schema)
   - [MongoDB Collections](#62-mongodb-collections)
7. [Security](#7-security)
   - [Authentication Flow](#71-authentication-flow)
   - [Two-Factor Authentication](#72-two-factor-authentication)
   - [Authorization & Roles](#73-authorization--roles)
   - [Rate Limiting](#74-rate-limiting)
   - [Security Headers](#75-security-headers)
8. [Messaging — Transactional Outbox](#8-messaging--transactional-outbox)
9. [Frontend](#9-frontend)
   - [Pages & Routes](#91-pages--routes)
   - [Auth Context & Axios](#92-auth-context--axios)
10. [API Reference](#10-api-reference)
11. [Configuration & Environment Variables](#11-configuration--environment-variables)
12. [Spring Profiles](#12-spring-profiles)
13. [Running Locally](#13-running-locally)
14. [Docker & Docker Compose](#14-docker--docker-compose)
15. [Database Migrations (Flyway)](#15-database-migrations-flyway)
16. [Encryption](#16-encryption)
17. [Audit Trail](#17-audit-trail)
18. [Outbox Relay Job](#18-outbox-relay-job)
19. [Frontend Component Reference](#19-frontend-component-reference)
20. [Default Credentials & Seed Data](#20-default-credentials--seed-data)
21. [Known Limitations & Roadmap](#21-known-limitations--roadmap)

---

## 1. Project Overview

**CampusOS** is a modular monolith for university operations. We've built it as a foundation for a complete campus management platform covering:

- Student admissions (full end-to-end implementation)
- Academic course catalog (scaffolded)
- Examinations and marks (scaffolded)
- Fee management (scaffolded)
- Hostel management (scaffolded)
- Placement drives (scaffolded)
- Admin dashboard with audit trails, user management, and reports

The backend is a **Spring Boot 4.1 / Java 25** application. The frontend is a **React 18 / Vite 6** single-page admin console.

---

## 2. Technology Stack

### Backend

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 25 |
| Framework | Spring Boot | 4.1.0 |
| Web | Spring MVC | (Boot-managed) |
| Security | Spring Security | (Boot-managed) |
| ORM | Spring Data JPA / Hibernate | (Boot-managed) |
| Relational DB | MySQL | 8.4 |
| Document DB | MongoDB | 7 |
| Cache / Sessions | Redis | 7 |
| Messaging | RabbitMQ | 3.13 |
| Migrations | Flyway | (Boot-managed) |
| JWT | jjwt | 0.12.6 |
| API Docs | springdoc-openapi | 3.0.0 |
| Build | Maven | 3.9+ |
| Code generation | Lombok | 1.18.46 |
| Coverage | JaCoCo | 0.8.12 |

### Frontend

| Layer | Technology | Version |
|---|---|---|
| Framework | React | 18.3 |
| Build tool | Vite | 6.0 |
| Router | react-router-dom | 7.x |
| HTTP client | Axios | 1.7 |
| Icons | lucide-react | 0.468 |

---

## 3. Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  React Admin Frontend                    │
│        (Vite · React 18 · react-router-dom · Axios)     │
│                  http://localhost:5173                   │
└────────────────────────┬────────────────────────────────┘
                         │ HTTP/JSON  (JWT Bearer)
                         ▼
┌─────────────────────────────────────────────────────────┐
│          Spring Boot 4.1 — Modular Monolith              │
│                   http://localhost:8080                  │
│                                                          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────┐  │
│  │   auth   │ │ admissions│ │  admin   │ │  common   │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────┘  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────┐  │
│  │  files   │ │  health  │ │ reports  │ │notificatio│  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────┘  │
└───┬──────────────┬────────────┬──────────────┬──────────┘
    │              │            │              │
    ▼              ▼            ▼              ▼
┌────────┐  ┌──────────┐  ┌────────┐  ┌────────────┐
│ MySQL  │  │ MongoDB  │  │ Redis  │  │  RabbitMQ  │
│  8.4   │  │    7     │  │   7   │  │    3.13    │
│(primary│  │(flexible │  │(tokens │  │(domain     │
│  data) │  │  docs)   │  │+cache) │  │  events)   │
└────────┘  └──────────┘  └────────┘  └────────────┘
```

### Design Principles

- **Modular monolith**: Each domain is a Java package under `com.campusos.modules.*` with its own controllers, services, DTOs, JPA entities, and MongoDB documents. No cross-module service injection — modules communicate via domain events through RabbitMQ.
- **Dual-database**: MySQL stores normalized, transactional records that need referential integrity. MongoDB stores variable or high-volume documents whose shape changes over time.
- **Transactional outbox**: Domain events are written to an `outbox_events` MySQL table within the same transaction as the business operation, then relayed to RabbitMQ by a background scheduler — eliminating the dual-write race condition.

---

## 4. Project Structure

```
campusos/
├── pom.xml                             # Maven build descriptor (Java 25, Boot 4.1)
├── Dockerfile                          # Multi-stage Docker build (Temurin 25)
├── docker-compose.yml                  # MySQL, MongoDB, Redis, RabbitMQ, app
├── README.md
├── SECURITY.md
├── DOCUMENTATION.md                    # ← This file
│
├── frontend/                           # React + Vite admin SPA
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       ├── App.jsx
│       ├── styles.css
│       ├── api/
│       │   └── axiosInstance.js
│       ├── auth/
│       │   ├── AuthContext.jsx
│       │   ├── Login.jsx
│       │   ├── Register.jsx
│       │   └── ProtectedRoute.jsx
│       └── pages/
│           ├── Dashboard.jsx
│           ├── Modules.jsx
│           ├── AccessDenied.jsx
│           ├── admin/
│           │   ├── AuditLogs.jsx
│           │   ├── Reports.jsx
│           │   └── UserManagement.jsx
│           └── admissions/
│               ├── AdmissionsList.jsx
│               ├── ApplicationDetail.jsx
│               └── CreateApplication.jsx
│
└── src/main/
    ├── resources/
    │   ├── application.yml             # Main config (env-var driven)
    │   ├── application-dev.yml         # Local dev overrides
    │   ├── application-local-docker.yml
    │   ├── application-prod.yml
    │   └── db/migration/
    │       ├── V1__initial_schema.sql
    │       ├── V2__seed_reference_data.sql
    │       ├── V3__security_hardening.sql
    │       ├── V4__seed_permissions.sql
    │       └── V5__outbox.sql
    └── java/com/campusos/
        ├── CampusOsApplication.java    # Entry point
        ├── auth/                       # Authentication & users
        ├── admin/                      # Admin dashboard & audit
        ├── modules/
        │   ├── admissions/             # Full implementation
        │   ├── academics/              # Stub
        │   ├── exams/                  # Stub
        │   ├── fees/                   # Stub
        │   ├── hostel/                 # Stub
        │   └── placements/             # Stub
        ├── common/                     # Shared utilities
        │   ├── event/                  # DomainEvent, DomainEventPublisher
        │   ├── exception/              # ApiException, GlobalExceptionHandler
        │   ├── outbox/                 # OutboxEvent, OutboxRelayJob
        │   ├── response/               # ApiResponse<T>
        │   ├── util/                   # JwtUtil, AesEncryptionService
        │   └── validation/             # FormDataSanitizer
        ├── config/
        │   ├── mongo/                  # MongoConfig, MongoRepositoryConfig
        │   ├── mysql/                  # MySqlDataSourceConfig, MySqlJpaConfig
        │   ├── rabbitmq/               # RabbitMQConfig
        │   ├── redis/                  # (auto-configured)
        │   ├── security/               # SecurityConfig, JwtAuthFilter, RateLimitFilter
        │   ├── web/                    # WebConfig
        │   ├── openapi/                # OpenAPI config
        │   ├── JacksonConfig.java
        │   └── SchedulingConfig.java
        ├── files/                      # File upload/download
        ├── health/                     # /api/health endpoint
        ├── notifications/              # Notification scaffolding
        └── reports/                    # Report scaffolding
```

---

## 5. Backend Modules

### 5.1 Auth Module

**Package:** `com.campusos.auth`

Handles user identity, authentication, and session management.

#### Entities (MySQL)

| Entity | Table | Description |
|---|---|---|
| `User` | `users` | Core user record. Stores hashed password, lock state, 2FA secret (AES-256 encrypted), timestamps. |
| `Role` | `roles` | Named role (ADMIN, FACULTY, STUDENT). |
| `UserRole` | `user_roles` | Many-to-many join between users and roles. |

#### Services

| Service | Responsibility |
|---|---|
| `AuthService` | Registration, login (with lockout check), 2FA flow, token issuance. |
| `RefreshTokenService` | Issues and revokes random 64-byte refresh tokens stored in Redis with TTL. |
| `TwoFactorService` | Generates TOTP secret (AES-256-GCM encrypted before DB write), verifies TOTP codes ±1 window. |
| `TwoFactorChallengeService` | Issues short-lived (5 min) Redis challenge IDs used between password verification and TOTP entry. |
| `LoginAttemptService` | Tracks failed login attempts; locks account for 15 minutes after 5 failures. |
| `PasswordPolicyService` | Enforces min 10 chars, upper/lower/digit/special, blocks common passwords. |
| `CustomUserDetailsService` | Spring Security `UserDetailsService` adapter. |
| `AuthDataInitializer` | Seeds default admin user (`admin@campusos.local` / `admin123`) on first startup. |

#### DTOs

| DTO | Fields |
|---|---|
| `LoginRequest` | `email`, `password` |
| `RegisterRequest` | `fullName`, `email`, `password`, `role` |
| `AuthResponse` | `token`, `tokenType`, `expiresInSeconds`, `user`, `twoFactorRequired`, `twoFactorChallengeId` |
| `UserSummary` | `id`, `fullName`, `email`, `roles` |
| `TwoFactorVerifyRequest` | `challengeId`, `code` |
| `TwoFactorSetupResponse` | `secret`, `otpAuthUri`, `enabled` |

#### Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user |
| `POST` | `/api/auth/login` | Public | Login; returns token or 2FA challenge |
| `POST` | `/api/auth/2fa/verify` | Public | Submit TOTP code for 2FA challenge |
| `POST` | `/api/auth/refresh` | Cookie | Exchange refresh cookie for new access token |
| `POST` | `/api/auth/logout` | Cookie | Revoke refresh token, expire cookie |
| `POST` | `/api/auth/2fa/enable` | ADMIN | Enable 2FA for the calling user |
| `POST` | `/api/auth/2fa/disable` | ADMIN | Disable 2FA for the calling user |

---

### 5.2 Admin Module

**Package:** `com.campusos.admin`

Dashboard statistics, user listing, and audit trail management.

#### Entities (MySQL)

| Entity | Table | Description |
|---|---|---|
| `AuditLog` | `audit_logs` | Structured audit entry with actor, action, entity, old/new values JSON, IP, user-agent. |

#### MongoDB Documents

| Document | Collection | Description |
|---|---|---|
| `AuditEvent` | `audit_events` | Rich MongoDB mirror of each audit log (full JSON payloads for analytics). |
| `NotificationLog` | `notification_logs` | Queued in-app notifications from domain events. |

#### Services

| Service | Responsibility |
|---|---|
| `AuditService` | Records audit entries to both MySQL and MongoDB. Parses IP from `X-Forwarded-For`. |
| `AdminDashboardService` | Returns aggregate counts: users, applications, applicants, audit logs, notifications. |
| `AdmissionCreatedListener` | RabbitMQ listener for `STUDENT_APPLICATION_CREATED`; creates an in-app notification log entry. |

#### Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/admin/stats` | ADMIN | Dashboard counts |
| `GET` | `/api/admin/users` | ADMIN | List all users |
| `GET` | `/api/admin/audit-logs` | ADMIN | Search audit logs (filter by actor, aggregateType, date range) |
| `GET` | `/api/admin/audit-logs.csv` | ADMIN | Full audit log as CSV download |

---

### 5.3 Admissions Module

**Package:** `com.campusos.modules.admissions`

The only fully implemented domain module. Covers applicant registration, application submission, entrance score capture, seat allocation, and dynamic form storage.

#### Entities (MySQL)

| Entity | Table | Description |
|---|---|---|
| `Department` | `departments` | Academic department with code and name. |
| `Program` | `programs` | Degree program linked to a department. |
| `Applicant` | `applicants` | Individual applicant profile (name, email, phone, DOB). |
| `Application` | `applications` | Admission application linking applicant and program. Contains status and merit score. |
| `EntranceScore` | `entrance_scores` | 1:1 with Application. Exam name, score, rank. |
| `SeatAllocation` | `seat_allocations` | 1:1 with Application. Tracks allocation round and category. |
| `ApplicationStatus` | — | Enum: `SUBMITTED`, (future: `UNDER_REVIEW`, `ACCEPTED`, `REJECTED`). |

#### MongoDB Documents

| Document | Collection | Description |
|---|---|---|
| `AdmissionFormSubmission` | `admission_form_submissions` | Variable program-specific form data (freeform `Map<String,Object>`), indexed by `applicationId`. |
| `AdmissionEvent` | `admission_events` | Domain event log entries for each admission lifecycle event. |

#### Services

| Service | Responsibility |
|---|---|
| `AdmissionService` | Full `createApplication` flow (MySQL writes + outbox event + MongoDB form save). Query methods for listing and retrieving applications and programs. |
| `AdmissionFormService` | Saves and retrieves MongoDB `AdmissionFormSubmission` documents. |
| `AdmissionEventService` | Records admission lifecycle events to MongoDB `AdmissionEvent` collection. |

#### Key Design Decision — Write Ordering

```
createApplication() [@Transactional]
  ├─ INSERT applicant       (MySQL)
  ├─ INSERT application     (MySQL)
  ├─ INSERT entrance_score  (MySQL)
  ├─ INSERT seat_allocation (MySQL)
  ├─ INSERT outbox_event    (MySQL — same transaction ✅)
  │
  └─ saveFormSubmission()   (MongoDB — best-effort, catch RuntimeException)

[COMMIT MySQL transaction]

OutboxRelayJob (scheduled every 10s)
  └─ convertAndSend to RabbitMQ
```

#### Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/admissions/applications` | ADMIN, FACULTY | Create new application |
| `GET` | `/api/admissions/applications` | ADMIN, FACULTY, STUDENT | List all applications |
| `GET` | `/api/admissions/applications/{id}` | Authenticated | Get application detail |
| `GET` | `/api/admissions/applications/{id}/form` | Authenticated | Get dynamic form data from MongoDB |
| `GET` | `/api/admissions/programs` | Authenticated | List all programs |

---

### 5.4 Common Package

**Package:** `com.campusos.common`

Shared utilities used across all modules.

#### `event`

| Class | Description |
|---|---|
| `DomainEvent` | Record: `eventType`, `aggregateType`, `aggregateId`, `payload`, `occurredAt` |
| `DomainEventPublisher` | Writes a row to `outbox_events` (must be called within a `@Transactional` context). |

#### `exception`

| Class | Description |
|---|---|
| `ApiException` | Runtime exception for business rule violations → `400 Bad Request`. |
| `ResourceNotFoundException` | Not-found sentinel → `404 Not Found`. |
| `GlobalExceptionHandler` | `@RestControllerAdvice` mapping exceptions to structured `ApiResponse` errors. Handles validation, auth, access-denied, and generic errors. |

#### `outbox`

| Class | Description |
|---|---|
| `OutboxEvent` | JPA entity for `outbox_events` table. |
| `OutboxEventRepository` | JPQL query for unpublished events with attempt cap. |
| `OutboxRelayJob` | `@Scheduled` job (default every 10s) that relays outbox rows to RabbitMQ and marks them published. |

#### `response`

| Class | Description |
|---|---|
| `ApiResponse<T>` | Standard envelope: `success`, `message`, `errorCode`, `data`, `timestamp`, `path`. |

#### `util`

| Class | Description |
|---|---|
| `JwtUtil` | Generates and validates HS256 JWTs using jjwt 0.12.6. Key loaded from Base64 env var at startup. |
| `AesEncryptionService` | AES-256-GCM encrypt/decrypt. Random 12-byte IV per encryption. Stored format: `Base64(IV):Base64(ciphertext+tag)`. |

#### `validation`

| Class | Description |
|---|---|
| `FormDataSanitizer` | Recursively validates MongoDB form data: blocks keys starting with `$` or containing `.` (MongoDB injection prevention), enforces max depth (5) and max keys (100). |

---

### 5.5 Config Package

**Package:** `com.campusos.config`

#### Security (`config.security`)

| Class | Description |
|---|---|
| `SecurityConfig` | Spring Security filter chain. Stateless JWT, CORS, CSP, HSTS, X-Frame-Options, role-based access rules. |
| `JwtAuthFilter` | `OncePerRequestFilter` that extracts Bearer token, validates it, and sets `SecurityContext`. Fails silently on invalid tokens. |
| `RateLimitFilter` | Redis-based IP rate limiter. Two windows: auth (5/15min) and API (120/60s). Fails-open if Redis is unreachable. |

#### Database

| Class | Description |
|---|---|
| `MySqlDataSourceConfig` | Configures the primary `DataSource` bean from env vars. |
| `MySqlJpaConfig` | `@EnableJpaRepositories` for all MySQL repositories + `EntityManagerFactory` + `TransactionManager`. |
| `MongoConfig` | `MongoClient` and `MongoTemplate` beans. |
| `MongoRepositoryConfig` | `@EnableMongoRepositories` for all MongoDB repositories. |

#### Messaging

| Class | Description |
|---|---|
| `RabbitMQConfig` | Declares `campusos.events` topic exchange, `campusos.admin.admissions` queue, binding (`admission.#`), `Jackson2JsonMessageConverter`, `RabbitTemplate`, and `SimpleRabbitListenerContainerFactory`. |

#### Other

| Class | Description |
|---|---|
| `JacksonConfig` | Configures `ObjectMapper` with `JavaTimeModule` for `Instant`/`LocalDate` serialization. |
| `SchedulingConfig` | `@EnableScheduling` for the outbox relay job and maintenance tasks. |

---

### 5.6 Files Module

**Package:** `com.campusos.files`

Scaffolded file upload and download (PDF, JPG, PNG). Files are stored on the local filesystem at `CAMPUSOS_UPLOAD_DIR` (default `./uploads`) and metadata is persisted in MySQL `stored_files` table.

---

### 5.7 Health Module

**Package:** `com.campusos.health`

Single endpoint:
- `GET /api/health` → `{ "status": "UP" }` — public, no auth required.

Spring Actuator also exposes:
- `GET /actuator/health` — public
- `GET /actuator/info` — ADMIN only
- `GET /actuator/metrics/**` — ADMIN only

---

### 5.8 Notifications Module

**Package:** `com.campusos.notifications`

Scaffolded in-app notification service. `NotificationLog` documents in MongoDB are written by `AdmissionCreatedListener` when a `STUDENT_APPLICATION_CREATED` event arrives from RabbitMQ.

---

### 5.9 Reports Module

**Package:** `com.campusos.reports`

Scaffolded report endpoints (admissions CSV, etc.). Exposes:
- `GET /api/reports/admissions` — admissions summary
- `GET /api/reports/admissions?format=csv` — CSV download

---

### 5.10 Stub Modules

The following modules have starter entities, repositories, and service skeletons in place. Business logic is marked with `TODO` placeholders:

| Module | Package | MySQL entities | MongoDB docs |
|---|---|---|---|
| Academics | `modules.academics` | `AcademicProgram`, `Course` | — |
| Exams | `modules.exams` | `Exam`, `MarksEntry` | Transcript snapshots |
| Fees | `modules.fees` | `FeeStructure`, `Invoice` | Fee receipts |
| Hostel | `modules.hostel` | `Hostel`, `Room` | Room allocation details |
| Placements | `modules.placements` | `Company`, `PlacementDrive` | Drive metadata |

---

## 6. Database Design

### 6.1 MySQL Schema

Managed by Flyway; migrations run automatically on startup.

```
roles ──────────────────────────────────── user_roles ──── users
  │                                                            │
  └── role_permissions ── permissions               failed_login_attempts
                                                    locked_until
                                                    two_factor_enabled
                                                    two_factor_secret_encrypted (AES-256-GCM)

departments ── programs ── applications ── applicants
                               │
                         ┌─────┴──────┐
                 entrance_scores   seat_allocations

academic_programs ── courses
exams ── marks_entries
fee_structures
invoices
companies ── placement_drives
hostels ── rooms
audit_logs
stored_files
outbox_events          ← transactional outbox for RabbitMQ delivery
```

#### Key Tables

**`users`**
```sql
id, email (unique), password_hash, full_name, enabled,
failed_login_attempts, locked_until,
two_factor_enabled, two_factor_secret_encrypted,
created_at, updated_at
```

**`applications`**
```sql
id, application_number (unique), applicant_id (FK),
program_id (FK), status, merit_score, submitted_at
```

**`outbox_events`**
```sql
id, event_type, aggregate_type, aggregate_id,
routing_key, payload_json, created_at,
published_at (NULL = unpublished), attempts, last_error
```

**`audit_logs`**
```sql
id, actor, user_id, roles, action, aggregate_type,
aggregate_id, ip_address, user_agent,
old_values_json, new_values_json, occurred_at
```

### 6.2 MongoDB Collections

| Collection | Document | Purpose |
|---|---|---|
| `admission_form_submissions` | `AdmissionFormSubmission` | Freeform program-specific form data, indexed by `applicationId` |
| `admission_events` | `AdmissionEvent` | Domain event log for each admission lifecycle step |
| `audit_events` | `AuditEvent` | Rich JSON mirror of MySQL audit logs |
| `notification_logs` | `NotificationLog` | In-app notification queue entries |

---

## 7. Security

### 7.1 Authentication Flow

```
Client                       Server
  │                             │
  ├─ POST /api/auth/login ─────►│
  │    { email, password }      │ 1. Find user by email
  │                             │ 2. assertNotLocked() — check lockedUntil
  │                             │ 3. authenticationManager.authenticate()
  │                             │ 4. recordSuccess() — reset failure count
  │                             │
  │◄─ { token, user } ─────────┤ 5a. No 2FA → return JWT + set refresh cookie
  │  (+ Set-Cookie: refresh)    │
  │                             │ 5b. 2FA enabled → return { twoFactorRequired: true, challengeId }
  │                             │
  ├─ POST /api/auth/2fa/verify ►│ 6. Consume challenge from Redis
  │    { challengeId, code }    │ 7. Verify TOTP (decrypt secret, check ±1 window)
  │◄─ { token, user } ─────────┤ 8. Return JWT + set refresh cookie
  │                             │
  ├─ POST /api/auth/refresh ───►│ 9. Read campusos_refresh cookie
  │  (cookie sent automatically)│ 10. Look up subject in Redis
  │◄─ { token, user } ─────────┤ 11. Issue new access token
  │                             │
  ├─ POST /api/auth/logout ────►│ 12. Delete refresh token from Redis
  │◄─ OK (expired cookie) ─────┤ 13. Set Max-Age=0 cookie
```

**Token parameters (defaults):**

| Parameter | Default | Env var |
|---|---|---|
| Access token TTL | 900 s (15 min) | `CAMPUSOS_JWT_EXPIRATION_SECONDS` |
| Refresh token TTL | 604800 s (7 days) | `CAMPUSOS_REFRESH_EXPIRATION_SECONDS` |
| Refresh cookie name | `campusos_refresh` | — |
| Refresh cookie secure flag | `false` (dev), `true` (prod) | `CAMPUSOS_REFRESH_COOKIE_SECURE` |

### 7.2 Two-Factor Authentication

CampusOS implements TOTP (RFC 6238 / Google Authenticator compatible) 2FA.

**Enrollment:**
1. `POST /api/auth/2fa/enable` (ADMIN only)
2. Server generates a 20-byte random secret
3. Secret is encrypted with AES-256-GCM before being saved to `users.two_factor_secret_encrypted`
4. Response includes the raw secret and an `otpauth://` URI for QR code scanning

**Verification:**
1. Login returns `{ twoFactorRequired: true, twoFactorChallengeId: "..." }`
2. A 32-byte random challenge ID is stored in Redis with 5-minute TTL
3. Client submits `{ challengeId, code }` to `POST /api/auth/2fa/verify`
4. Server decrypts stored secret, computes TOTP for windows `t-1`, `t`, `t+1` (±30s tolerance)
5. Challenge is consumed (deleted from Redis) on first successful use

### 7.3 Authorization & Roles

Three roles are seeded at startup:

| Role | Access |
|---|---|
| `ADMIN` | All endpoints including `/api/admin/**`, `/swagger-ui/**`, `/actuator/info`, `/actuator/metrics/**` |
| `FACULTY` | Admissions read/write, reports |
| `STUDENT` | Admissions read only |

Endpoint authorization is enforced at two levels:
1. **`SecurityConfig`** — `requestMatchers()` rules for URL patterns
2. **`@PreAuthorize`** — method-level on individual controller actions

Fine-grained **permissions** are seeded in `role_permissions` (e.g., `ADMISSIONS_VIEW`, `AUDIT_VIEW`) for future service-level checks.

### 7.4 Rate Limiting

Implemented as a Servlet filter (`RateLimitFilter`) using Redis `INCR` + `EXPIRE`:

| Window | Limit | Scope |
|---|---|---|
| `/api/auth/*` | 5 requests / 15 min | Per IP |
| All other `/api/*` | 120 requests / 60 s | Per IP |

- Fails-open if Redis is unreachable (allows request through with a warning log)
- Returns `429 Too Many Requests` with `Retry-After` header on violation
- All limits configurable via env vars

### 7.5 Security Headers

Configured in `SecurityConfig.headers()`:

| Header | Value |
|---|---|
| `Content-Security-Policy` | `default-src 'self'; frame-ancestors 'none'` |
| `X-Frame-Options` | `DENY` |
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` |

CORS is configured per `CAMPUSOS_CORS_ALLOWED_ORIGINS` (default: `http://localhost:5173`).

---

## 8. Messaging — Transactional Outbox

CampusOS uses the **Transactional Outbox pattern** to guarantee reliable message delivery to RabbitMQ without dual-write race conditions.

### How It Works

```
[Business Transaction]
    └── @Transactional method
         ├── INSERT into MySQL tables
         └── INSERT into outbox_events (same transaction)
         
[COMMIT]

[OutboxRelayJob — runs every 10 seconds]
    ├── SELECT * FROM outbox_events WHERE published_at IS NULL LIMIT 50
    ├── For each row:
    │    ├── rabbitTemplate.convertAndSend(exchange, routingKey, payloadJson)
    │    ├── UPDATE outbox_events SET published_at = NOW()
    │    └── (on failure: increment attempts, set last_error)
    └── Save all rows
```

### RabbitMQ Topology

| Resource | Name | Type |
|---|---|---|
| Exchange | `campusos.events` | Topic, durable |
| Queue | `campusos.admin.admissions` | Durable |
| Binding | `admission.#` | Admission events → admin queue |

### Routing Key Convention

Routing keys are computed as: `{aggregateType.toLowerCase()}.{eventType.toLowerCase().replace('_','.')}`

Example: `STUDENT_APPLICATION_CREATED` in aggregate `ADMISSION` → `admission.student.application.created`

### Retry Behaviour

- Events are retried up to 5 times (configurable via `MAX_ATTEMPTS` in `OutboxRelayJob`)
- Failed events record the error message in `last_error`
- Events exceeding `MAX_ATTEMPTS` are skipped but never deleted (for manual inspection)

---

## 9. Frontend

React 18 SPA built with Vite 6, using plain CSS (no Tailwind).

### 9.1 Pages & Routes

| Route | Component | Access |
|---|---|---|
| `/login` | `Login.jsx` | Public |
| `/register` | `Register.jsx` | Public |
| `/dashboard` | `Dashboard.jsx` | Authenticated |
| `/modules` | `Modules.jsx` | Authenticated |
| `/admissions` | `AdmissionsList.jsx` | All roles |
| `/admissions/new` | `CreateApplication.jsx` | ADMIN, FACULTY |
| `/admissions/:id` | `ApplicationDetail.jsx` | All roles |
| `/admin/audit-logs` | `AuditLogs.jsx` | ADMIN |
| `/admin/reports` | `Reports.jsx` | ADMIN, FACULTY |
| `/admin/users` | `UserManagement.jsx` | ADMIN |
| `/access-denied` | `AccessDenied.jsx` | Authenticated |
| `*` | Redirect to `/dashboard` | — |

### 9.2 Auth Context & Axios

**`AuthContext.jsx`** provides:
- `user` — decoded `UserSummary` stored in `sessionStorage`
- `token` — JWT string from `sessionStorage`
- `isAuthenticated` — boolean
- `login(email, password)` — calls `/api/auth/login`, handles 2FA branch
- `verifyTwoFactor(challengeId, code)` — calls `/api/auth/2fa/verify`
- `register(payload)` — calls `/api/auth/register`
- `logout()` — calls `/api/auth/logout`, clears storage

**`axiosInstance.js`** intercepts:
- **Requests** — attaches `Authorization: Bearer <token>` from `sessionStorage`
- **401 responses** — silently calls `POST /api/auth/refresh`, retries original request; on failure redirects to `/login`
- **403 responses** — redirects to `/access-denied`

**`ProtectedRoute.jsx`** — redirects unauthenticated users to `/login`.

**Sidebar (`Shell` in `App.jsx`)** — navigation links are filtered by the user's roles array using `user?.roles?.includes(...)`.

---

## 10. API Reference

### Standard Response Envelope

All endpoints return:
```json
{
  "success": true,
  "message": "Human-readable message",
  "errorCode": null,
  "data": { ... },
  "timestamp": "2026-08-16T13:45:00Z",
  "path": null
}
```

Error responses:
```json
{
  "success": false,
  "message": "Validation failed",
  "errorCode": "VALIDATION_001",
  "data": { "email": "must be a valid email" },
  "timestamp": "2026-08-16T13:45:00Z",
  "path": null
}
```

### Error Codes

| Code | HTTP Status | Meaning |
|---|---|---|
| `VALIDATION_001` | 400 | Bean validation failed |
| `REQUEST_001` | 400 | Business rule violation (ApiException) |
| `NOT_FOUND_001` | 404 | Resource not found |
| `AUTH_001` | 401 | Invalid credentials |
| `AUTH_002` | 401 | Authentication required |
| `AUTHZ_001` | 403 | Access denied |
| `RATE_LIMIT_001` | 429 | Too many requests |
| `SERVER_001` | 500 | Unexpected server error |

### Full Endpoint List

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/health` | Public | Application health check |
| `GET` | `/actuator/health` | Public | Spring Actuator health |
| `POST` | `/api/auth/register` | Public | Register user |
| `POST` | `/api/auth/login` | Public | Login |
| `POST` | `/api/auth/2fa/verify` | Public | Verify TOTP code |
| `POST` | `/api/auth/refresh` | Cookie | Refresh access token |
| `POST` | `/api/auth/logout` | Cookie | Logout |
| `POST` | `/api/auth/2fa/enable` | ADMIN | Enable 2FA |
| `POST` | `/api/auth/2fa/disable` | ADMIN | Disable 2FA |
| `GET` | `/api/admin/stats` | ADMIN | Dashboard counts |
| `GET` | `/api/admin/users` | ADMIN | All users |
| `GET` | `/api/admin/audit-logs` | ADMIN | Audit log search |
| `GET` | `/api/admin/audit-logs.csv` | ADMIN | Audit log CSV export |
| `GET` | `/api/admissions/programs` | Authenticated | Program list |
| `POST` | `/api/admissions/applications` | ADMIN, FACULTY | Create application |
| `GET` | `/api/admissions/applications` | All roles | List applications |
| `GET` | `/api/admissions/applications/{id}` | Authenticated | Application detail |
| `GET` | `/api/admissions/applications/{id}/form` | Authenticated | MongoDB form data |
| `POST` | `/api/files/upload` | Authenticated | Upload file |
| `GET` | `/api/files/{fileId}` | Authenticated | Download file |
| `POST` | `/api/notifications/test` | Authenticated | Test notification |
| `GET` | `/api/notifications` | Authenticated | List notifications |
| `GET` | `/api/reports/admissions` | ADMIN, FACULTY | Admissions report |
| `GET` | `/swagger-ui/index.html` | ADMIN | OpenAPI UI |

---

## 11. Configuration & Environment Variables

All configuration is in `application.yml` with environment variable overrides. The default values are suitable for local development only.

| Variable | Default | Description |
|---|---|---|
| `PORT` | `8080` | HTTP server port |
| `CAMPUSOS_MYSQL_URL` | `jdbc:mysql://localhost:3306/campusos?...` | MySQL JDBC URL |
| `CAMPUSOS_MYSQL_USERNAME` | `campusos` | MySQL username |
| `CAMPUSOS_MYSQL_PASSWORD` | `campusos` | MySQL password |
| `CAMPUSOS_MONGODB_URI` | `mongodb://localhost:27017/campusos` | MongoDB URI |
| `CAMPUSOS_REDIS_HOST` | `localhost` | Redis host |
| `CAMPUSOS_REDIS_PORT` | `6379` | Redis port |
| `CAMPUSOS_RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `CAMPUSOS_RABBITMQ_PORT` | `5672` | RabbitMQ AMQP port |
| `CAMPUSOS_RABBITMQ_USERNAME` | `campusos` | RabbitMQ username |
| `CAMPUSOS_RABBITMQ_PASSWORD` | `campusos` | RabbitMQ password |
| `CAMPUSOS_JWT_SECRET` | *(dev key)* | ⚠️ Base64 JWT signing key — **must change in production** |
| `CAMPUSOS_JWT_EXPIRATION_SECONDS` | `900` | Access token TTL (seconds) |
| `CAMPUSOS_REFRESH_EXPIRATION_SECONDS` | `604800` | Refresh token TTL (seconds) |
| `CAMPUSOS_REFRESH_COOKIE_SECURE` | `false` | Set `true` for HTTPS-only cookie |
| `CAMPUSOS_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,...` | Comma-separated allowed origins |
| `CAMPUSOS_AUTH_RATE_LIMIT_CAPACITY` | `5` | Auth endpoint requests per window |
| `CAMPUSOS_AUTH_RATE_LIMIT_WINDOW_SECONDS` | `900` | Auth rate limit window |
| `CAMPUSOS_API_RATE_LIMIT_CAPACITY` | `120` | API requests per window |
| `CAMPUSOS_API_RATE_LIMIT_WINDOW_SECONDS` | `60` | API rate limit window |
| `CAMPUSOS_UPLOAD_DIR` | `./uploads` | Local file upload directory |
| `CAMPUSOS_UPLOAD_MAX_BYTES` | `5242880` | Max file size (5 MB) |
| `CAMPUSOS_ENCRYPTION_KEY` | *(dev key)* | ⚠️ Base64 AES-256 key — **must change in production** — generate with `openssl rand -base64 32` |
| `CAMPUSOS_OUTBOX_RELAY_CRON` | `*/10 * * * * *` | Outbox relay schedule (Spring cron) |
| `CAMPUSOS_OUTBOX_BATCH_SIZE` | `50` | Max events processed per relay cycle |

> **⚠️ Production warning:** `CAMPUSOS_JWT_SECRET` and `CAMPUSOS_ENCRYPTION_KEY` are pre-set to insecure dev defaults. **Always override both in any deployed environment.**

---

## 12. Spring Profiles

| Profile | Purpose | Key differences |
|---|---|---|
| *(default)* | Bare config, requires all env vars set | — |
| `dev` | Local development against Docker deps | MySQL URL defaults, logging at DEBUG, refresh cookie insecure |
| `local-docker` | Full Docker Compose local stack | Docker container hostnames for all services |
| `prod` | Production | `refresh-cookie-secure: true`, reduced logging |

Activate a profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
# or
java -jar app.jar --spring.profiles.active=prod
```

---

## 13. Running Locally

### Prerequisites

- Java 25 (Temurin recommended)
- Maven 3.9+
- Node.js 20+ and npm
- Docker Desktop

### Option A — Full Docker Compose (easiest)

```bash
# In the project root
docker compose up -d --build

# Frontend (in a separate terminal)
cd frontend
npm install
npm run dev
```

- API: http://localhost:8080
- Frontend: http://localhost:5173
- RabbitMQ management: http://localhost:15672 (campusos / campusos)

### Option B — Docker infra + local backend

```bash
# Start only infrastructure
docker compose up -d mysql mongodb redis rabbitmq

# Run backend with dev profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Run frontend
cd frontend && npm install && npm run dev
```

### Option C — IDE

1. Start Docker Compose infrastructure (Option B, first command)
2. Run `CampusOsApplication` main class with VM option `-Dspring.profiles.active=dev`
3. Start frontend as above

---

## 14. Docker & Docker Compose

### Dockerfile

Multi-stage build:

```
Stage 1 (build): maven:3.9-eclipse-temurin-25
  - Caches dependencies (dependency:go-offline)
  - Builds fat JAR

Stage 2 (runtime): eclipse-temurin:25-jre
  - Non-root user: campusos
  - Exposes port 8080
  - Entrypoint: java -jar app.jar
```

### docker-compose.yml Services

| Service | Image | Port | Volume |
|---|---|---|---|
| `mysql` | `mysql:8.4` | 3306 | `mysql_data` |
| `mongodb` | `mongo:7` | 27017 | `mongo_data` |
| `redis` | `redis:7-alpine` | 6379 | `redis_data` |
| `rabbitmq` | `rabbitmq:3.13-management` | 5672, 15672 | `rabbitmq_data` |
| `app` | Local build | 8080 | — |

The `app` service uses `depends_on` with health check conditions:
- Waits for `mysql` to pass `mysqladmin ping`
- Waits for `mongodb` to respond to `db.adminCommand('ping')`
- Starts after `redis` and `rabbitmq` begin (no health check)

---

## 15. Database Migrations (Flyway)

Flyway runs automatically on application startup. All migrations are in `src/main/resources/db/migration/`.

| Version | File | Description |
|---|---|---|
| V1 | `V1__initial_schema.sql` | All initial tables: roles, users, user_roles, departments, programs, applicants, applications, entrance_scores, seat_allocations, academic_programs, courses, exams, marks_entries, fee_structures, invoices, companies, placement_drives, hostels, rooms, audit_logs |
| V2 | `V2__seed_reference_data.sql` | Seeds ADMIN/FACULTY/STUDENT roles; CSE, ECE, BUS departments; BTECH-CSE and MBA programs; academic_programs records |
| V3 | `V3__security_hardening.sql` | Adds `failed_login_attempts`, `locked_until`, `two_factor_enabled`, `two_factor_secret_encrypted` to `users`; adds IP/user-agent/JSON columns to `audit_logs`; creates `permissions` and `role_permissions` tables; creates `stored_files` table |
| V4 | `V4__seed_permissions.sql` | Seeds 8 permissions; grants all to ADMIN; grants view/edit/exam/report subset to FACULTY; grants ADMISSIONS_VIEW to STUDENT |
| V5 | `V5__outbox.sql` | Creates `outbox_events` table for transactional outbox pattern |

---

## 16. Encryption

### AES-256-GCM (`AesEncryptionService`)

Used to encrypt the TOTP shared secret before storing in `users.two_factor_secret_encrypted`.

**Algorithm:** AES-256 in GCM mode (authenticated encryption)

**Key:** 32-byte key from `CAMPUSOS_ENCRYPTION_KEY` (Base64-encoded). Validated at startup — throws `IllegalStateException` if the decoded key is not exactly 32 bytes.

**Storage format:** `Base64(12-byte IV) : Base64(ciphertext + 16-byte auth-tag)`

Each encryption generates a fresh random IV, so identical plaintexts produce different ciphertexts.

**Generate a production key:**
```bash
openssl rand -base64 32
```

---

## 17. Audit Trail

Every significant write action is recorded in two places simultaneously:

| Store | Collection/Table | Purpose |
|---|---|---|
| MySQL | `audit_logs` | Queryable, filterable, exportable as CSV |
| MongoDB | `audit_events` | Rich JSON with full payload for analytics |

**Fields recorded:**
- `actor` (email)
- `userId`
- `roles`
- `action` (e.g., `CREATE`)
- `aggregateType` (e.g., `Application`)
- `aggregateId`
- `ipAddress` (respects `X-Forwarded-For`)
- `userAgent`
- `oldValuesJson`
- `newValuesJson`
- `occurredAt`

**Currently audited actions:**
- `CREATE Application` — on every new admission application

**Admin API for querying:**
```bash
# Filter by actor and date
GET /api/admin/audit-logs?actor=admin@campusos.local&from=2026-01-01T00:00:00Z

# Export all as CSV
GET /api/admin/audit-logs.csv
```

---

## 18. Outbox Relay Job

**Class:** `OutboxRelayJob` in `com.campusos.common.outbox`

| Setting | Default | Config |
|---|---|---|
| Schedule | Every 10 seconds | `CAMPUSOS_OUTBOX_RELAY_CRON` |
| Batch size | 50 events | `CAMPUSOS_OUTBOX_BATCH_SIZE` |
| Max attempts | 5 | Hardcoded in `MAX_ATTEMPTS` |

The job:
1. Queries `outbox_events` for rows where `published_at IS NULL AND attempts < 5`, ordered oldest-first
2. For each row: calls `rabbitTemplate.convertAndSend(exchange, routingKey, payloadJson)`
3. On success: sets `publishedAt = now()`
4. On failure: increments `attempts`, sets `lastError`
5. Saves all rows in a single transaction

---

## 19. Frontend Component Reference

### Auth Components

| Component | File | Description |
|---|---|---|
| `AuthProvider` | `auth/AuthContext.jsx` | Context provider wrapping the entire app. Manages token + user state in `sessionStorage`. |
| `Login` | `auth/Login.jsx` | Two-phase login form: email/password → optional TOTP entry. Pre-fills with dev credentials. |
| `Register` | `auth/Register.jsx` | Registration form with role selection. |
| `ProtectedRoute` | `auth/ProtectedRoute.jsx` | Wrapper that redirects to `/login` if not authenticated. |

### Layout

| Component | File | Description |
|---|---|---|
| `Shell` | `App.jsx` | Sidebar layout with role-filtered navigation links and user info footer. |
| `ProtectedShell` | `App.jsx` | Combines `ProtectedRoute` + `Shell`. |

### Pages

| Component | File | Description |
|---|---|---|
| `Dashboard` | `pages/Dashboard.jsx` | Welcome page with role display. |
| `Modules` | `pages/Modules.jsx` | Module status overview. |
| `AccessDenied` | `pages/AccessDenied.jsx` | 403 landing page. |
| `AdmissionsList` | `pages/admissions/AdmissionsList.jsx` | Table of all applications with status pills. New button shown only to ADMIN/FACULTY. |
| `ApplicationDetail` | `pages/admissions/ApplicationDetail.jsx` | Detail view of a single application including form data. |
| `CreateApplication` | `pages/admissions/CreateApplication.jsx` | Multi-field form. Loads program list from API. Sends sanitized form data payload. |
| `AuditLogs` | `pages/admin/AuditLogs.jsx` | Audit log table (ADMIN only). |
| `Reports` | `pages/admin/Reports.jsx` | Report links (ADMIN/FACULTY). |
| `UserManagement` | `pages/admin/UserManagement.jsx` | User list (ADMIN only). |

---

## 20. Default Credentials & Seed Data

> ⚠️ Change these immediately in any non-development environment.

### Default Admin User

| Field | Value |
|---|---|
| Email | `admin@campusos.local` |
| Password | `admin123` |
| Role | `ADMIN` |

Seeded by `AuthDataInitializer` on first startup if no admin exists.

### Infrastructure Defaults

| Service | Username | Password |
|---|---|---|
| MySQL | `campusos` | `campusos` |
| RabbitMQ | `campusos` | `campusos` |
| MongoDB | *(no auth)* | — |
| Redis | *(no auth)* | — |

### Seeded Programs

| Code | Name | Level | Department |
|---|---|---|---|
| `BTECH-CSE` | B.Tech Computer Science | UNDERGRADUATE | Computer Science and Engineering |
| `MBA` | Master of Business Administration | POSTGRADUATE | School of Business |

---

## 21. Known Limitations & Roadmap

### Current Limitations

| Area | Status |
|---|---|
| Stub modules (Academics, Exams, Fees, Hostel, Placements) | Entities and repositories exist; business logic is `TODO` |
| Ownership checks | Not enforced per-student/faculty; all authenticated users can read all applications |
| Email notifications | Infrastructure exists (Spring Mail dependency in POM); no email templates or sending logic implemented |
| 2FA for all roles | Currently limited to ADMIN via `@PreAuthorize("hasRole('ADMIN')")` |
| Pagination | `listApplications` returns all rows; no pagination implemented |
| Application status transitions | Only `SUBMITTED` status exists; no review/accept/reject workflow |
| File serving | `stored_files` metadata table exists; serving logic is scaffolded |
| OpenAPI auth | Swagger UI is behind ADMIN role; JWT auth header is not auto-populated |

### Planned Improvements

- Implement business logic for all 5 stub modules
- Add pagination (`Page<T>`) to list endpoints
- Add application status workflow (review → interview → accept/reject)
- Implement email notification templates using Spring Mail
- Add per-resource ownership checks
- Move to a KMS (e.g., AWS Secrets Manager or HashiCorp Vault) for encryption key management
- Add integration test suite with Testcontainers
- CI/CD pipeline with GitHub Actions
