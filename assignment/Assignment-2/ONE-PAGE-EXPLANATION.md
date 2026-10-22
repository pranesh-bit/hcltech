# One-Page Explanation — Assignment 2 (Modern Java 8–21)

This assignment demonstrates **Stream API analytics**, **`Optional`**, **Text Blocks**, and **Switch Expressions** in Java 17 on a dataset of 12 `Student` records.

## 1. Stream Pipelines (`filter`, `count`, `mapToInt`, `max`, `average`)
- **`filter()` + `count()`:** Filters students with `marks >= 50` and counts passing students (`9`).
- **`mapToInt()` + `max()`:** Extracts primitive `int` marks via `Student::getMarks` into an `IntStream` and returns `OptionalInt` (`94`).
- **`mapToInt()` + `average()`:** Computes the arithmetic mean across all marks and returns `OptionalDouble` (`66.58`).
- **Empty-Collection Safety:** Guard checks return `0` or `OptionalInt.empty()` / `OptionalDouble.empty()` when the list is null or empty, and callers provide defaults via `.orElse(0)` / `.orElse(0.0)`.

## 2. Safe Lookup with `Optional<Student>`
- `findStudentById(students, id)` uses `filter(...)` + `findFirst()` to return `Optional<Student>` instead of `null`, avoiding `NullPointerException` and unsafe `.get()` calls.
- **`ifPresentOrElse()`** prints the student when found (`ID 104`) or a clear message when absent (`ID 999`).
- **`orElse()`** supplies a fallback name (`"Unknown Student"`) when no student matches.

## 3. Text Blocks (`"""`) for Report Formatting
- `generateReport()` uses a Java Text Block (`""" ... """`) with `.formatted(...)` to lay out a clean, aligned multi-line summary report showing total, passed, failed, highest, average, and each student's grade without manual `\n` concatenation.

## 4. Switch Expressions for Grade Mapping
- `GradeCalculator.calculateGrade(int marks)` validates that marks lie in `0–100` (throwing `IllegalArgumentException` otherwise), divides `marks / 10`, and uses a Java 17 arrow `switch` expression (`case 10, 9 -> "A"`, `8 -> "B"`, `7 -> "C"`, `6 -> "D"`, `5 -> "E"`, `default -> "F"`) with no fall-through `break` statements.
