# Day 26 — Spring Boot Fundamentals

## 1. Objective
Demonstrate Spring Boot auto-configuration, starters (`web` + `actuator`), layered packages (`controller`, `service`, `config`), externalized settings via `@ConfigurationProperties`, and environment switching with `dev` / `prod` YAML profiles.

## 2. Externalized Settings (`app.platform.*`)
Bound in [`PlatformProperties.java`](./src/main/java/com/hcl/day26/config/PlatformProperties.java):
1. `serviceName`
2. `environment`
3. `maxBatchSize`

| Profile | `serviceName` | `environment` | `maxBatchSize` | Port |
|---|---|---|---|---|
| `dev` ([`application-dev.yml`](./src/main/resources/application-dev.yml)) | Insurance Domain Starter (DEV) | DEVELOPMENT | 10 | 8081 |
| `prod` ([`application-prod.yml`](./src/main/resources/application-prod.yml)) | Insurance Domain Starter (PROD) | PRODUCTION | 250 | 8082 |

## 3. Project Deliverable
The main MVP in [`project/`](../../project/README.md) uses the same layered Spring Boot architecture (`api`, `jpa`, `config`) and YAML profile setup ([`application.yml`](../../project/src/main/resources/application.yml) for local MySQL, [`application-prod.yml`](../../project/src/main/resources/application-prod.yml) for prod, [`application-test.yml`](../../project/src/test/resources/application-test.yml) for tests).

## 4. Run & View Auto-Configuration Report (`--debug`)
```powershell
mvn clean test
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```
- Platform info endpoint: `GET /api/v1/platform/info`
- Actuator endpoints: `GET /actuator/health`, `GET /actuator/beans`
