# One-Page Summary — Assignment 10: SOLID and Design Patterns

1. **SRP Violation & Fix:** Inspected `LegacyOrderProcessor` (validation + DB access + email sending) and refactored into `OrderValidator`, `OrderRepository` (`InMemoryOrderRepository`), `NotificationSender`, and `OrderCheckoutService`.
2. **Strategy Pattern:** `DiscountStrategy` implemented by `NoDiscountStrategy`, `PercentageDiscountStrategy`, and `FlatThresholdDiscountStrategy`.
3. **Constructor Injection on Abstractions:** `OrderCheckoutService` accepts `OrderRepository`, `NotificationSender`, and `DiscountStrategy` interfaces via constructor injection (verified cleanly with spy/in-memory doubles in `Assignment10SolidAndPatternsTest`).
4. **Factory, Adapter, Repository, Builder:** Implemented `NotificationFactory`, `LegacySmsAdapter`, `OrderRepository`, and `OrderSummary.builder()`, documented with Mermaid class diagrams and anti-overengineering rationale in [DESIGN_RATIONALE_AND_DIAGRAMS.md](./DESIGN_RATIONALE_AND_DIAGRAMS.md).
