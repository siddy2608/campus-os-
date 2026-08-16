# CampusOS Security

## Auth Flow

CampusOS handles authentication with short-lived JWT access tokens and HTTP-only refresh-token cookies.

- Access tokens expire after `CAMPUSOS_JWT_EXPIRATION_SECONDS` seconds, default `900`.
- Refresh tokens are stored server-side in Redis and sent as the `campusos_refresh` HTTP-only cookie.
- `POST /api/auth/refresh` exchanges a valid refresh cookie for a new access token.
- `POST /api/auth/logout` revokes the refresh token and expires the cookie.
- Password registration requires at least 10 characters with uppercase, lowercase, digit, and special character.
- Login failures are tracked and accounts are temporarily locked after repeated failed attempts.

## 2FA

Admins can enable or disable TOTP 2FA through:

- `POST /api/auth/2fa/enable`
- `POST /api/auth/2fa/disable`

Password login issues a short-lived 2FA challenge before a TOTP code can be verified. The current implementation stores the 2FA secret in the new user security column; production deployments should replace this with KMS-backed encryption before storing real secrets.

## Roles And Permissions

The schema now includes `permissions` and `role_permissions` for fine-grained authorization. Existing controller rules still preserve the current ADMIN, FACULTY, and STUDENT behavior while the permission model is phased into service-level checks.

Seeded permissions include:

- `ADMISSIONS_VIEW`
- `ADMISSIONS_EDIT`
- `FEES_MANAGE`
- `EXAM_MODIFY`
- `PLACEMENT_MANAGE`
- `HOSTEL_MANAGE`
- `AUDIT_VIEW`
- `REPORT_VIEW`

## Rate Limiting

API rate limiting is enabled for `/api/**`.

- Auth endpoints default to 5 requests per 15 minutes per IP.
- General API endpoints default to 120 requests per minute per IP.
- Limits are configurable through `CAMPUSOS_*_RATE_LIMIT_*` environment variables.

## Audit Trail

Critical actions record structured audit entries in MySQL and MongoDB. Admission application creation logs actor, roles, entity, timestamp, IP address, user agent, and changed values.

Admins can review:

- `GET /api/admin/audit-logs`
- `GET /api/admin/audit-logs.csv`

## Reporting Security Issues

Report suspected vulnerabilities privately to the CampusOS maintainers. Include reproduction steps, impact, affected endpoints, and any relevant logs without sharing passwords, tokens, or personal data.

## Known Limitations

- Full ownership checks for every student/faculty resource are partially implemented and should be completed per module.
- 2FA secret encryption is scaffolded but should be backed by a real KMS or vault before production.
- The current rate limiter is in-process for global API throttling; use Redis-backed distributed limiting when running multiple backend instances.
