# Assignment 4 — Maven, IDE, and Debugging (Java 17)

## Objectives
1. Create a Maven Java project using the standard directory structure (`src/main/java`, `src/test/java`, `pom.xml`).
2. Add an external dependency (`org.apache.commons:commons-lang3:3.18.0`) and justify why it is needed.
3. Run Maven `compile`, `test`, and `package` phases.
4. Implement a logical defect, diagnose it using breakpoints and variable inspection, and verify the fix.
5. Inspect a reproduced stack trace to identify the exception type, source location, and next debugging step.

## Project Structure
```text
Assignment-4/
├── .gitignore
├── pom.xml
├── README.md
├── ONE-PAGE-EXPLANATION.md
├── DEBUGGING_AND_STACKTRACE_REPORT.md
├── sample-output.txt
└── src/
    ├── main/java/assignment4/
    │   ├── PremiumReceiptFormatter.java
    │   ├── PremiumDiscountCalculator.java
    │   ├── PremiumInputParser.java
    │   └── Assignment4App.java
    └── test/java/assignment4/
        └── Assignment4Test.java
```

## External Dependency Justification
`pom.xml` includes `org.apache.commons:commons-lang3:3.18.0` for null-safe string normalization (`StringUtils.normalizeSpace`), capitalization (`StringUtils.capitalize`), abbreviation (`StringUtils.abbreviate`), and defensive validation (`Validate.notBlank`, `Validate.isTrue`).

## How to Build, Test, and Run
```bash
mvn clean compile
mvn test
mvn package
java -jar target/assignment-4-maven-debugging-1.0.0.jar
```

Full submission report (student details, breakpoint inspection, stack trace breakdown, and learning reflection) is in [`DEBUGGING_AND_STACKTRACE_REPORT.md`](./DEBUGGING_AND_STACKTRACE_REPORT.md).

## Sample Output
```text
=== Assignment 4: Maven, External Dependency & Debugging ===

1. Commons Lang3 Sanitization:
   Normalized Customer : Pranesh Raj Srikanth
   Abbreviated Summary : Cashless hospitalization claim for emer...

2. Breakpoint Defect Comparison (Base=12500.00, Discount=15%):
   Defective (int division 15 / 100) : INR 12500.00
   Fixed (float division 15 / 100.0) : INR 10625.00

3. Reproduced Stack Trace Inspection:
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
