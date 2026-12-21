# Security Flow, JWT Theory & Sample Config Review — Assignment 7

## 1. Login-to-Protected-Request Flow (Stateless JWT)

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Login as POST /api/auth/login
    participant AuthMgr as AuthenticationManager + BCrypt
    participant JwtSvc as JwtService (HS256)
    participant Filter as JwtAuthenticationFilter
    participant SecCtx as SecurityContextHolder
    participant Api as Protected Endpoint (/api/student/* or /api/admin/*)

    Client->>Login: Username & password (test credentials)
    Login->>AuthMgr: Authenticate credentials
    AuthMgr-->>Login: Authenticated UserDetails + roles
    Login->>JwtSvc: Sign JWT (sub, roles, iat, exp)
    JwtSvc-->>Client: 200 OK { token, expiresInSeconds }

    Client->>Filter: GET /api/admin/audit (Authorization: Bearer <token>)
    Filter->>JwtSvc: Verify signature & exp timestamp
    alt Signature invalid or token expired
        JwtSvc-->>Filter: JwtException
        Filter-->>Client: 401 Unauthorized JSON
    else Token valid
        Filter->>SecCtx: Set UsernamePasswordAuthenticationToken + roles
        SecCtx->>Api: Check role rule (hasRole / hasAnyRole)
        alt Role missing (e.g. STUDENT -> /api/admin/*)
            Api-->>Client: 403 Forbidden JSON
        else Role permitted
            Api-->>Client: 200 OK Resource JSON
        end
    end
```

---

## 2. Token Expiry, Signature Validation & Refresh-Token Risks

### Token Expiry (`exp`)
- Short-lived access tokens (e.g., `15 minutes` / `900000 ms` in this project) limit the **blast radius** if a token is stolen: since stateless JWTs are not tracked in a session table on every read, a leaked token remains valid until `exp` passes.
- `JwtService.parseAndValidate()` automatically rejects any token whose `exp` is earlier than the current clock.

### Signature Validation
- A JWT has three Base64Url parts: `header.payload.signature`. Notice **header and payload are encoded, NOT encrypted** — anyone can decode them.
- The **signature** (`HMAC-SHA256` with server secret or `RS256` private/public key pair) proves integrity and authenticity. If an attacker edits `"roles": ["ROLE_STUDENT"]` to `["ROLE_ADMIN"]`, `parseAndValidate()` fails immediately with `SignatureException` → `401 Unauthorized`.

### Refresh-Token Risks & Mitigations
Because refresh tokens live much longer (days or weeks) than access tokens, they introduce specific security risks:
1. **Theft via XSS if stored in `localStorage`:** Store refresh tokens in `HttpOnly`, `Secure`, `SameSite=Strict` cookies rather than browser JS storage.
2. **Stolen token replay if no rotation:** Implement **refresh token rotation** (each refresh issues a new refresh token and invalidates the old one) and **reuse detection** (if an already-used token is replayed, revoke the user's entire token family).
3. **No server-side revocation on logout/compromise:** Persist refresh token hashes (or `jti` IDs) in a store so logout or password reset revokes them immediately.
4. **Over-permissive refresh scope:** Refresh endpoints should only mint new access tokens, never authorize destructive actions directly.

---

## 3. Sample Vulnerable Security Configuration Review

Consider this flawed sample configuration:

```java
@Bean
SecurityFilterChain badFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/**").permitAll()
            .requestMatchers("/admin/**").authenticated())
        .httpBasic(Customizer.withDefaults())
        .build();
}
```
Paired with hardcoded `"secret123"` JWT signing and `NoOpPasswordEncoder`.

### Identified Weaknesses & Fixes (>= 5 Required)

| # | Weakness / Missing Control | Why It Is Dangerous | Proper Fix |
|---:|---|---|---|
| 1 | `.requestMatchers("/api/**").permitAll()` before specific rules | Spring evaluates matchers **top-down** — `/api/**` opens all API endpoints publicly! | Permit only `/api/public/**` and `/api/auth/login`, put specific role matchers (`hasRole("ADMIN")`) first, and end with `.anyRequest().authenticated()`. |
| 2 | `.requestMatchers("/admin/**").authenticated()` without roles | Any logged-in `STUDENT` can access `/admin/**` because only authentication (not role authorization) is checked! | Enforce `.hasRole("ADMIN")` plus `@PreAuthorize("hasRole('ADMIN')")` on controller/service methods. |
| 3 | Missing `SessionCreationPolicy.STATELESS` with `csrf().disable()` | Disabling CSRF while Spring still creates cookie-based `JSESSIONID` sessions exposes stateful endpoints to Cross-Site Request Forgery. | Set `SessionCreationPolicy.STATELESS` for pure Bearer-JWT APIs (never rely on cookies without CSRF). |
| 4 | Weak hardcoded JWT secret (`"secret123"`) | Attackers can brute-force short secrets offline and forge valid `ADMIN` JWTs. | Require a 256-bit+ (`>= 32` byte) random secret injected via environment variables (`${JWT_SECRET}`). |
| 5 | Plaintext / `NoOpPasswordEncoder` | Database breach exposes every user's password directly. | Always hash passwords with `BCryptPasswordEncoder` (or Argon2). |
| 6 | No token expiry (`exp`) validation or short TTL | Leaked JWTs grant permanent access forever. | Set short `exp` (5–15 min) on access tokens and enforce strict expiry verification on every request. |
| 7 | Missing custom JSON `401`/`403` error handlers & brute-force protection | Unhandled filter exceptions leak HTML redirects/stack hints, and unlimited `/login` retries allow password stuffing. | Configure `AuthenticationEntryPoint` (`401`) and `AccessDeniedHandler` (`403`) returning clean JSON, plus rate-limiting on `/api/auth/login`. |
