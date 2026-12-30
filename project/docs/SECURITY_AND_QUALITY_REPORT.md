# Security, Testing & Code Quality Report (Modules 7 & 8 — Days 31–36)

## 1. AI Security Configuration Review (Day 31)
When reviewing AI-generated Spring Security + JWT scaffolding for this project, the following flaws were caught and eliminated:

1. **Over-broad `permitAll()` rule ordering:** Putting `.requestMatchers("/api/**").permitAll()` before role rules disables auth globally.  
   *Fix (`SecurityConfig`):* Only `/api/v1/auth/**`, Swagger `/v3/api-docs/**` + `/swagger-ui/**`, and read-only `GET /api/v1/products/**` are public; admin catalog mutations require `ROLE_ADMIN`, claim adjudication/settlements/reports require `ROLE_CLAIMS_OFFICER` or `ROLE_ADMIN`, and `.anyRequest().authenticated()` catches everything else.
2. **Missing `SessionCreationPolicy.STATELESS` with `csrf().disable()`:** Disabling CSRF while still creating HTTP sessions leaves cookie sessions vulnerable to CSRF.  
   *Fix:* Explicitly set `SessionCreationPolicy.STATELESS` because clients authenticate via `Authorization: Bearer <token>`.
3. **Unrotated / unrevocable refresh tokens:** Stateless refresh endpoints without persistence allow stolen tokens to be replayed indefinitely.  
   *Fix (`AuthService` + `RefreshTokenEntity`):* Stored refresh tokens in JPA (`refresh_tokens` table), enforced expiry checks, revoked tokens on `/logout`, and implemented **rotation** on `/refresh` so reusing an old refresh token fails with `401`.
4. **Weak secret & plaintext test accounts:**  
   *Fix:* Encoded user passwords with `BCryptPasswordEncoder` in `UserAccountEntity` (`user_accounts`) and moved JWT settings into externalized `JwtProperties` (`${JWT_SECRET}`).

---

## 2. Coding Standards, Best Practices & Logging (Days 33–34)
- **Separation of concerns & shallow nesting:** Controllers only map HTTP + `@Valid` DTOs; services enforce business rules and transactions; repositories stay clean.
- **No magic numbers:** Constants live in `InsuranceConstants` (`QUOTE_VALIDITY_DAYS`, prefixes) and `JwtProperties` (`expirationMs`, `refreshExpirationMs`).
- **Logging standards:** Services (`PolicyLifecycleJpaService`, `ClaimWorkflowJpaService`, `AuthService`, `JwtAuthenticationFilter`) use SLF4J `Logger` for domain events without logging passwords, JWT strings, or sensitive customer PII.

---

## 3. Code Coverage (JaCoCo) & SonarQube Guide (Days 34–35)
- **Run with JaCoCo coverage report (JDK 21):**
  ```powershell
  $env:JAVA_HOME="C:\Program Files\Java\jdk-21"
  mvn clean test
  # Open: target/site/jacoco/index.html
  ```
- **Interpreting coverage vs quality:** High line coverage never proves bug-free behavior on its own—assertions must test negative paths (`401`, `403`, `409`, `422`), exact `BigDecimal` calculations, and state transitions (`ArgumentCaptor` + `verify(..., never())`).
- **SonarQube Scan:**
  ```powershell
  mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<token>
  ```
  *(Configured in `sonar-project.properties` to ingest `target/site/jacoco/jacoco.xml`.)*

---

## 4. AI-Generated Mock Test Review (Day 35)
Common defects caught when reviewing AI-generated Mockito unit tests:
1. **Over-broad `any()` stubbing masking bugs:** AI often writes `when(repo.save(any())).thenReturn(dummy)` without checking *what* fields were computed.  
   *Fix (`PolicyLifecycleMockitoTest` & `ClaimWorkflowMockitoTest`):* Used `@Captor ArgumentCaptor<PolicyEntity>` and `ArgumentCaptor<SettlementEntity>` to verify exact `sumInsured`, `endDate`, `SettlementStatus.COMPLETED`, and `quotedPremium`.
2. **Missing negative `never()` assertions:** Verifying an exception is thrown isn't enough if a bug still wrote to the repository first.  
   *Fix:* Added `verify(quoteRepository, never()).save(any())` on inactive-product quotes and `verify(settlementRepository, never()).save(any())` when settling a `SUBMITTED` claim.
