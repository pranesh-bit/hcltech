# SOLID Refactoring, Class Diagrams & Design Rationale — Assignment 10

## 1. Single Responsibility Violation & Refactoring (`before` -> `after`)

- **Problem (`before/LegacyOrderProcessor`):** One class handled input validation, storage writes, and SMTP notification formatting. Changing email delivery or storage required opening and re-testing validation and checkout logic together.
- **Solution (`after/`):** Split into single-purpose collaborators coordinated by `OrderCheckoutService` via **constructor injection of interfaces** (`OrderRepository`, `NotificationSender`, `DiscountStrategy`).

```mermaid
classDiagram
    class OrderCheckoutService {
        -OrderValidator validator
        -OrderRepository orderRepository
        -NotificationSender notificationSender
        -DiscountStrategy discountStrategy
        +placeOrder(orderId, recipient, amount, coupon) OrderSummary
    }
    class OrderValidator {
        +validate(orderId, recipient, amount) void
    }
    class OrderRepository {
        <<interface>>
        +save(OrderSummary) void
        +findByOrderId(String) Optional~OrderSummary~
    }
    class InMemoryOrderRepository
    class NotificationSender {
        <<interface>>
        +send(recipient, message) void
    }
    class EmailNotificationSender
    class LegacySmsAdapter {
        -LegacyThirdPartySmsClient legacyClient
        +send(recipient, message) void
    }
    class DiscountStrategy {
        <<interface>>
        +applyDiscount(BigDecimal) BigDecimal
    }
    class PercentageDiscountStrategy
    class FlatThresholdDiscountStrategy
    class NoDiscountStrategy

    OrderCheckoutService --> OrderValidator
    OrderCheckoutService --> OrderRepository
    OrderCheckoutService --> NotificationSender
    OrderCheckoutService --> DiscountStrategy
    OrderRepository <|.. InMemoryOrderRepository
    NotificationSender <|.. EmailNotificationSender
    NotificationSender <|.. LegacySmsAdapter
    DiscountStrategy <|.. PercentageDiscountStrategy
    DiscountStrategy <|.. FlatThresholdDiscountStrategy
    DiscountStrategy <|.. NoDiscountStrategy
```

---

## 2. Appropriate Use Cases for Factory, Adapter, Repository & Builder

| Pattern | Implemented Example | When It Is Justified |
|---|---|---|
| **Factory** | `NotificationFactory.createSender(Channel)` | When object creation varies by config/runtime channel (`EMAIL` vs `SMS`) and callers should stay decoupled from concrete wiring. |
| **Adapter** | `LegacySmsAdapter` wrapping `LegacyThirdPartySmsClient` | When integrating an external/legacy SDK whose method signature (`dispatchSmsPacket(phone, text, priority)`) does not match your clean domain interface (`send(recipient, message)`). |
| **Repository** | `OrderRepository` (`InMemoryOrderRepository` / JPA) | When business services need persistence-agnostic operations (`save`, `findByOrderId`) so unit tests run in-memory and production swaps in SQL/JPA cleanly. |
| **Builder** | `OrderSummary.builder()` | When an immutable domain/DTO object has several parameters plus optional fields (`couponCode`), avoiding unreadable telescoping constructors. |

---

## 3. Why Unnecessary Patterns Hurt Maintainability

Introducing a design pattern without a real design pressure (violating **YAGNI** and **KISS**) makes a codebase **harder** to maintain:
1. **Indirection & cognitive overhead:** Wrapping a single static helper or single JPA save call inside an extra `AbstractFactory` + `Facade` + `Strategy` forces developers to trace 4–5 files just to read one line of logic.
2. **Boilerplate explosion:** Maintaining extra interfaces, factories, and builders for code that has only **one** implementation doubles refactoring cost whenever a parameter changes.
3. **Harder debugging & onboarding:** Beginners and reviewers struggle to see which runtime implementation runs behind unnecessary interfaces, slowing bug diagnosis without delivering flexibility anyone actually uses.
