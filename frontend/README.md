# CampusOS Frontend

React + Vite admin UI for CampusOS.

## Run

```bash
npm install
npm run dev
```

The app uses `VITE_API_BASE_URL` when provided, otherwise `http://localhost:8080`.

## Auth Notes

- The access token is stored in `sessionStorage`.
- The refresh token is managed by the backend as an HTTP-only cookie.
- API calls use `withCredentials: true` so refresh/logout cookies are sent.
- A `401` response triggers `/api/auth/refresh`; a `403` redirects to `/access-denied`.
- Registration shows a password strength meter aligned with the backend password policy.
- Login switches to a 2FA code prompt when the backend returns `twoFactorRequired`.

## Admin Pages

- `/admin/audit-logs`
- `/admin/reports`
- `/admin/users`

These routes are shown only for roles that can use them.
