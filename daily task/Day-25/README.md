# Day 25 — Spring Core Concepts (`NotificationLab`)

## 1. Objective
Demonstrate Spring Core IoC container concepts without XML boilerplate or field injection:
- Constructor-based dependency injection (`NotificationService`)
- `@Component`, `@Service`, `@Configuration`, and `@Bean`
- Disambiguating multiple implementations (`EmailNotificationSender` with `@Primary` vs `SmsNotificationSender` selected via `@Qualifier("smsSender")`)
- Bean lifecycle callbacks (`@PostConstruct` & `@PreDestroy`)
- `singleton` vs `prototype` scopes verified with `System.identityHashCode`

## 2. Project Deliverable
See [`project/docs/BEAN_PLAN.md`](../../project/docs/BEAN_PLAN.md) for the complete Spring bean and constructor-injection map of our **Insurance Policy & Claims Management System**.

## 3. Run & Test
```powershell
mvn clean test
mvn compile exec:java -Dexec.mainClass=com.hcl.day25.NotificationLabApp
```
