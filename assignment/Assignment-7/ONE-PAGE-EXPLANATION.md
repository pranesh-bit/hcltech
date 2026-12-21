# One-Page Summary & Security Review Checklist — Assignment 7

## Architecture Summary
- **Authentication:** `POST /api/auth/login` verifies test credentials via `AuthenticationManager` + `BCryptPasswordEncoder` and returns a signed HS256 JWT (`sub`, `roles`, `iat`, `exp`).
- **Stateless Filter:** `JwtAuthenticationFilter` parses `Authorization: Bearer <token>`, validates signature + expiration via `JwtService`, and populates `SecurityContextHolder` per request (`SessionCreationPolicy.STATELESS`).
- **Authorization Rules (`SecurityConfig`):**
  - Public: `/api/public/health`, `/api/auth/login`
  - Student + Admin (`hasAnyRole("STUDENT", "ADMIN")`): `/api/student/profile`, `/api/student/grades`
  - Admin only (`hasRole("ADMIN")`): `/api/admin/audit`, `POST /api/admin/students`

## Security Review Checklist
- [x] Specific public routes permitted only; all other routes require authentication (`.anyRequest().authenticated()`).
- [x] Least-privilege RBAC enforced (`STUDENT` gets `403 Forbidden` on `/api/admin/**`).
- [x] `SessionCreationPolicy.STATELESS` enabled when CSRF is disabled for Bearer JWT APIs.
- [x] Passwords hashed with `BCryptPasswordEncoder` (no plaintext passwords in memory or logs).
- [x] JWT signed with >= 32-byte key (`JWT_SECRET` env override supported) and bounded 15-minute expiration (`900s`).
- [x] Invalid, tampered, or expired JWTs fail closed with clean JSON `401 Unauthorized` without leaking stack traces.
- [x] Only test-only credentials (`student`/`student123`, `admin`/`admin123`) used in tests/docs.
