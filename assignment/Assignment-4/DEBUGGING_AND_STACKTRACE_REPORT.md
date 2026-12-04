# Assignment 4 — Maven, IDE, and Debugging (Submission Report)

- **Assignment Number:** Assignment 4 — Maven, IDE, and Debugging
- **Student Name:** Pranesh Raj Srikanth
- **GitHub Repository:** https://github.com/pranesh-bit/hcltech/tree/main/assignment/Assignment-4
- **Build Tool & Runtime:** Apache Maven + Java 17 (`maven-compiler-plugin` 3.13.0, JUnit Jupiter 5.10.2)

---

## 1. Problem Statement
1. Build a standard Maven Java project (`src/main/java`, `src/test/java`, `pom.xml`).
2. Add one external dependency and explain why the project requires it.
3. Run Maven `compile`, `test`, and `package` lifecycle phases.
4. Implement a program containing a logical defect, identify it using IDE breakpoints and variable inspection, and document the fix.
5. Inspect a reproduced stack trace to identify the exception type, likely source, and next debugging step.

---

## 2. Approach & External Dependency Justification
- **External Dependency Added:** `org.apache.commons:commons-lang3:3.18.0` in [`pom.xml`](./pom.xml).
- **Why Required:** In `PremiumReceiptFormatter`, customer names and claim descriptions arrive with irregular whitespace, mixed casing, or null/blank inputs. `commons-lang3` provides `StringUtils.normalizeSpace()`, `StringUtils.capitalize()`, `StringUtils.abbreviate()`, and `Validate.notBlank()` / `Validate.isTrue()`, avoiding error-prone hand-rolled regexes and repetitive null-guard boilerplate.

---

## 3. Logical Defect, Breakpoint Inspection & Fix

### Defective Code (`PremiumDiscountCalculator.java`)
```java
double discountFactor = discountPercent / 100; // Logical defect: int / int truncates to 0
double discountAmount = basePremium * discountFactor;
return basePremium - discountAmount;
```

### Breakpoint & Variable Inspection Findings
1. Placed a line breakpoint on `double discountAmount = basePremium * discountFactor;` inside `calculateNetPremiumWithIntegerDivisionDefect(12500.00, 15)`.
2. Inspected local variables in the IDE debugger Variables pane:
   - `basePremium` = `12500.0` (`double`)
   - `discountPercent` = `15` (`int`)
   - `discountFactor` = `0.0` (`double`) — **unexpected!**
3. **Root Cause:** Because both `discountPercent` (`15`) and literal `100` are `int`, Java performed integer division (`15 / 100 == 0`) *before* widening to `double`.

### Correction Applied
```java
double discountFactor = discountPercent / 100.0; // Floating-point division yields 0.15
double discountAmount = basePremium * discountFactor;
double netPremium = basePremium - discountAmount;
return Math.round(netPremium * 100.0) / 100.0;
```
- Verified in `Assignment4Test`: `calculateNetPremium(12500.00, 15)` returns `10625.00` instead of `12500.00`.

---

## 4. Stack Trace Inspection (`PremiumInputParser`)

### Reproduced Stack Trace
```text
java.lang.NumberFormatException: For input string: "INR 12,500"
	at java.base/jdk.internal.math.FloatingDecimal.check(FloatingDecimal.java:1751)
	at java.base/jdk.internal.math.FloatingDecimal.scanSymbolic(FloatingDecimal.java:1724)
	at java.base/jdk.internal.math.FloatingDecimal.readJavaFormatString(FloatingDecimal.java:1335)
	at java.base/jdk.internal.math.FloatingDecimal.parseDouble(FloatingDecimal.java:61)
	at java.base/java.lang.Double.parseDouble(Double.java:993)
	at assignment4.PremiumInputParser.convertToDouble(PremiumInputParser.java:25)
	at assignment4.PremiumInputParser.parsePremiumAmount(PremiumInputParser.java:13)
	at assignment4.Assignment4App.main(Assignment4App.java:37)
```

### Analysis
1. **Exception Type:** `java.lang.NumberFormatException` (unchecked `IllegalArgumentException` subclass).
2. **Likely Source:** `assignment4.PremiumInputParser.convertToDouble(PremiumInputParser.java:25)`, invoked by `parsePremiumAmount` (`line 13`) from `Assignment4App.main` (`line 37`). `Double.parseDouble("INR 12,500")` fails because `"INR "` and the thousands comma `,` are non-numeric characters.
3. **Next Debugging Step:** Set a breakpoint at `PremiumInputParser.java:25` (or inspect `cleaned` returned by `cleanCurrencyText`), then strip currency prefixes/commas (`"INR"`, `","`) or parse with `NumberFormat.getNumberInstance(Locale.US)` / `DecimalFormat` before calling `Double.parseDouble`.

---

## 5. Maven Lifecycle Evidence & Learning Reflection
- `mvn clean compile`: Compiled 4 main source files targeting Java 17 (`BUILD SUCCESS`).
- `mvn test`: Ran 4 JUnit 5 tests in `Assignment4Test` — `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`.
- `mvn package`: Built `target/assignment-4-maven-debugging-1.0.0.jar` and copied `commons-lang3-3.18.0.jar` into `target/lib/`.
- **Learning Reflection:** Maven enforces predictable directory conventions and reproducible dependency resolution across IDEs. Pairing IDE breakpoints with variable inspection reveals silent arithmetic bugs (such as integer division truncation) that compile without warnings, while reading application frames bottom-up in a stack trace pinpoints the exact input sanitization gap.
