# Day 37 — Authentication & Authorization (Spring Security Filter Chain + RBAC)

## Topics Implemented
- In-DB users (`AppUserEntity`) with `BCryptPasswordEncoder` password hashes and `AppUserDetailsService`.
- `SecurityFilterChain` with `SessionCreationPolicy.STATELESS`, CORS configuration (`CorsConfigurationSource`), URL-based RBAC (`USER` vs `ADMIN`), `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")`, and custom `401 Unauthorized` / `403 Forbidden` JSON responses.
- Seeded test-only accounts (`reader`/`reader123` `USER`, `librarian`/`admin123` `ADMIN`), verified via `Day37SecurityIntegrationTest` and [postman_collection.json](./postman_collection.json).

## Insurance Project Mapping (`project/`)
- `UserAccountEntity` + `CustomUserDetailsService` + `BCryptPasswordEncoder` in `project/src/main/java/com/insurance/security/SecurityConfig.java`.
- Project roles: `ADMIN`, `CLAIMS_OFFICER`, `POLICYHOLDER`.

## Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn clean test
```
