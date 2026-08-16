# CampusOS

CampusOS is a modular monolith backend and admin dashboard for handling university operations like admissions, academics, exams, fees, and hostels.

## Stack

- Java 21+, Spring Boot, Spring Web, Spring Security, JWT + refresh-token cookies
- Spring Data JPA with MySQL 8 for transactional records
- Spring Data MongoDB with MongoDB 7 for flexible documents, snapshots, and logs
- Redis for caching
- RabbitMQ for domain events
- Flyway for relational schema migrations
- React + Vite admin frontend with Axios, protected routing, refresh handling, audit, and reports pages

## Architecture

```text
React Admin UI
      |
      v
Spring Boot Modular Monolith
      |
      +--> MySQL: users, roles, admissions core, academic catalog, fees, placements, hostel core, audit logs
      |
      +--> MongoDB: dynamic admission forms, events, transcript snapshots, placement metadata, notifications
      |
      +--> Redis: cached catalog lookups
      |
      +--> RabbitMQ: domain events such as STUDENT_APPLICATION_CREATED
```

The backend uses packages as module boundaries under `com.campusos.modules`. Admissions is implemented end to end; the other modules provide starter entities, documents, services, and controllers with TODO markers for the next domain workflows.

## Run Locally

Prerequisites: Java 25+, Maven, Node.js 18+, Docker Desktop.

Start infrastructure and the backend container:

```bash
docker compose up -d --build
```

Or run dependencies only and start the backend from source:

```bash
docker compose up -d mysql mongodb redis rabbitmq
mvn spring-boot:run
```

Start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` and log in with:

- Email: `admin@campusos.local`
- Password: `admin123`

RabbitMQ management is available at `http://localhost:15672` with `campusos` / `campusos`.

## Configuration

The main settings can be overridden with environment variables:

- `CAMPUSOS_MYSQL_URL`
- `CAMPUSOS_MYSQL_USERNAME`
- `CAMPUSOS_MYSQL_PASSWORD`
- `CAMPUSOS_MONGODB_URI`
- `CAMPUSOS_REDIS_HOST`
- `CAMPUSOS_REDIS_PORT`
- `CAMPUSOS_RABBITMQ_HOST`
- `CAMPUSOS_RABBITMQ_USERNAME`
- `CAMPUSOS_RABBITMQ_PASSWORD`
- `CAMPUSOS_JWT_SECRET`
- `CAMPUSOS_JWT_EXPIRATION_SECONDS`
- `CAMPUSOS_REFRESH_EXPIRATION_SECONDS`
- `CAMPUSOS_CORS_ALLOWED_ORIGINS`
- `CAMPUSOS_AUTH_RATE_LIMIT_CAPACITY`
- `CAMPUSOS_API_RATE_LIMIT_CAPACITY`
- `CAMPUSOS_UPLOAD_DIR`

## Profiles

- `dev`: MySQL-backed local development profile.
- `local-docker`: MySQL, MongoDB, Redis, and RabbitMQ through Docker Compose.
- `prod`: secure refresh cookie and stricter production defaults.

Example:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local-docker
```

## Security Features

CampusOS now includes:

- Short-lived access tokens, default 15 minutes.
- HTTP-only refresh-token cookie with `/api/auth/refresh` and `/api/auth/logout`.
- Password policy validation for new accounts.
- Temporary account locks after repeated failed logins.
- Optional admin 2FA setup and challenge-based TOTP verification.
- Explicit CORS configuration and security headers.
- API rate limiting with `429` and `Retry-After`.
- Correlation IDs on requests through `X-Correlation-ID`.
- Structured audit logs in MySQL and MongoDB.
- Admin audit log JSON and CSV endpoints.
- Secure file upload scaffolding for PDF/JPG/PNG files.
- Basic notifications, reports, OpenAPI, actuator, and frontend admin pages.

See `SECURITY.md` for auth flow, roles, limitations, and reporting guidance.

## New Admin/API Areas

- `GET /api/health`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `POST /api/auth/2fa/enable`
- `POST /api/auth/2fa/verify`
- `GET /api/admin/audit-logs`
- `GET /api/admin/audit-logs.csv`
- `GET /api/admin/users`
- `GET /api/reports/admissions`
- `GET /api/reports/admissions?format=csv`
- `POST /api/files/upload`
- `GET /api/files/{fileId}`
- `POST /api/notifications/test`
- `GET /api/notifications`

## Data Split

MySQL stores normalized, transactional records that need referential integrity: users, roles, departments, programs, applicants, applications, entrance scores, seat allocations, and audit records.

MongoDB stores variable or high-volume documents where the shape changes over time: dynamic admission forms, admission events, transcript snapshots, notification logs, placement metadata, and rich complaint details.

## Useful API Calls

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@campusos.local\",\"password\":\"admin123\"}"
```

Create an application using the returned token:

```bash
curl -X POST http://localhost:8080/api/admissions/applications \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "{\"applicant\":{\"firstName\":\"Asha\",\"lastName\":\"Rao\",\"email\":\"asha.rao@example.edu\",\"phone\":\"9999999999\",\"dateOfBirth\":\"2006-04-12\"},\"programId\":1,\"entranceScore\":{\"examName\":\"Campus Entrance\",\"score\":91.5,\"rank\":42},\"formData\":{\"parentName\":\"Meera Rao\",\"preferredHostel\":true}}"
```
