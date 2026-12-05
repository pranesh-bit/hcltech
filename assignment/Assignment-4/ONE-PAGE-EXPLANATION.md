# One-Page Explanation — Assignment 4 (Maven, IDE, and Debugging)

This assignment covers standard Maven project structure, external dependency integration, build lifecycle execution, breakpoint debugging, and stack trace analysis.

## 1. Standard Maven Layout & External Dependency (`commons-lang3`)
- Uses `src/main/java/assignment4/`, `src/test/java/assignment4/`, and `pom.xml` targeting Java 17 with JUnit Jupiter 5.10.2.
- Adds `org.apache.commons:commons-lang3:3.18.0` for `StringUtils.normalizeSpace()`, `StringUtils.capitalize()`, `StringUtils.abbreviate()`, and `Validate` preconditions in `PremiumReceiptFormatter` and `PremiumDiscountCalculator`.
- `maven-dependency-plugin` copies runtime dependencies into `target/lib/`, and `maven-jar-plugin` writes `Class-Path` + `Main-Class` into `MANIFEST.MF` so `java -jar` runs directly.

## 2. Maven Lifecycle Verification
- `mvn clean compile` compiled all 4 main source files (`BUILD SUCCESS`).
- `mvn test` passed all 4 unit tests in `Assignment4Test` (`0` failures, `0` errors).
- `mvn package` generated `assignment-4-maven-debugging-1.0.0.jar` and bundled `commons-lang3-3.18.0.jar`.

## 3. Breakpoint Debugging & Stack Trace Analysis
- **Logical Defect Fixed:** `discountPercent / 100` used integer division (`15 / 100 == 0`), producing zero discount (`INR 12500.00`). Breakpoint inspection revealed `discountFactor = 0.0`; changing `100` to `100.0` fixed the net premium to `INR 10625.00`.
- **Stack Trace Inspected:** Passing `"INR 12,500"` triggered `NumberFormatException` at `PremiumInputParser.convertToDouble(PremiumInputParser.java:25)`, identifying the exact non-numeric input and the next step (strip currency codes/commas before parsing).
