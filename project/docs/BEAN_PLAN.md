# Insurance Policy & Claims MVP — Spring Bean & DI Plan (Day 25)

All Spring beans in `project/` use **constructor injection** (immutable `final` fields, no `@Autowired` field injection) and standard layered stereotypes (`@RestController`, `@Service`, `@Repository`, `@Component`, `@Configuration`).

---

## 1. Configuration, Infrastructure & Startup Beans

| Bean / Class | Stereotype & Scope | Dependencies Injected (Constructor) | Role in MVP |
|---|---|---|---|
| `InsurancePlatformApplication` | `@SpringBootApplication` (`singleton`) | — | Entry point bootstrapping component scan and auto-configuration |
| `InsuranceBeanConfig` | `@Configuration` (`singleton`) | `@Value("${spring.application.name}")` | Registers utility & metadata beans |
| `systemClock` (`Clock`) | `@Bean` (`singleton`) | — | UTC `Clock` injected into services for quote validity and policy issuance dates |
| `ReferenceTokenGenerator` | `@Bean` (`@Scope("prototype")`) | — | Produces unique prefix codes (`QUO-`, `POL-`, `CLM-`, `SET-PAY-`) via `ObjectProvider` |
| `LifecycleRegistry` | `@Bean` (`singleton`) | `appName` | Demonstrates `@PostConstruct` initialization & `@PreDestroy` cleanup |
| `insuranceOpenApi` (`OpenAPI`) | `@Bean` (`singleton`) | — | Configures Swagger UI / OpenAPI 3.0 title and description |
| `ProductDataInitializer` | `@Component` (`CommandLineRunner`, `singleton`) | `ProductJpaRepository` | Seeds starter Health, Motor, and Life products only when `products` is empty |

---

## 2. Strategy / Domain Helper & Service Beans (`@Service`)

| Bean Class | Scope | Constructor Dependencies | Responsibilities |
|---|---|---|---|
| `PremiumCalculator` | `singleton` | *(Stateless)* | Computes `basePremium * (requestedSumInsured / coverageLimit)` using `BigDecimal` |
| `ProductCatalogJpaService` | `singleton` | `ProductJpaRepository` | CRUD, lookup by ID or code, type filtering, soft deactivation |
| `PolicyLifecycleJpaService` | `singleton` | `CustomerJpaRepository`, `ProductCatalogJpaService`, `PremiumCalculator`, `QuoteJpaRepository`, `PolicyJpaRepository`, `ObjectProvider<ReferenceTokenGenerator>`, `Clock` | Customer registration/update/delete, quote calculation/acceptance, `@Transactional` 1-year policy issuance & cancellation |
| `ClaimWorkflowJpaService` | `singleton` | `PolicyJpaRepository`, `ClaimJpaRepository`, `SettlementJpaRepository`, `ObjectProvider<ReferenceTokenGenerator>` | `@Transactional` claim submission, remaining coverage checks, `SUBMITTED -> UNDER_REVIEW -> APPROVED/REJECTED -> SETTLED` transitions, settlement recording & claims ratio report |

---

## 3. Data Access Beans (Spring Data `JpaRepository` Proxies)

Spring Data JPA generates runtime proxy beans (`singleton`) for:
- `CustomerJpaRepository` (`CustomerEntity`)
- `ProductJpaRepository` (`ProductEntity`)
- `QuoteJpaRepository` (`QuoteEntity`)
- `PolicyJpaRepository` (`PolicyEntity`)
- `ClaimJpaRepository` (`ClaimEntity`)
- `SettlementJpaRepository` (`SettlementEntity`)

---

## 4. Web Controller & Advice Beans (`@RestController` / `@RestControllerAdvice`)

| Bean Class | Base Path | Constructor Dependencies |
|---|---|---|
| `CustomerController` | `/api/v1/customers` | `PolicyLifecycleJpaService` |
| `ProductController` | `/api/v1/products` | `ProductCatalogJpaService` |
| `QuoteAndPolicyController` | `/api/v1` | `PolicyLifecycleJpaService` |
| `ClaimController` | `/api/v1/claims` | `ClaimWorkflowJpaService` |
| `SettlementController` | `/api/v1/settlements` | `ClaimWorkflowJpaService` |
| `ReportController` | `/api/v1/reports` | `ClaimWorkflowJpaService` |
| `GlobalExceptionHandler` | `@RestControllerAdvice` | *(Stateless)* — translates exceptions into consistent RFC 7807 `ProblemDetail` JSON |
