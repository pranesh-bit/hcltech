# Assessment 2 — Question 1: Student Performance Analytics & Management System

## Overview
Implements the **Student Performance Analytics and Management System** using **Modern Java (8–21)**:
- **Encapsulated Domain Model (`Student`):** Stores `studentId`, `studentName`, `department`, `semester`, and marks in 3 subjects with validation and immutable subject marks (`List.of`).
- **Streams, Lambdas & Functional Interfaces:**
  - `Predicate<Student>` + `.filter()` for students scoring `> 75%`.
  - `.mapToDouble(Student::getTotalMarks).average()` and `.mapToDouble(Student::getPercentage).average()`.
  - `Collectors.groupingBy()` with `Collectors.toUnmodifiableList()` for immutable department grouping.
  - `Comparator` with method references (`Student::getTotalMarks`, `Student::getStudentName`) for descending ranking.
- **Null Safety & Immutability:** `Optional<Student>` lookup with `orElseThrow(StudentNotFoundException::new)` plus `List.copyOf`, `List.of`, and `Collections.unmodifiableMap`.
- **Asynchronous Reporting:** `CompletableFuture.supplyAsync` + `thenCombine` generating department-wise statistics and overall toppers asynchronously.

## Run & Test
```powershell
mvn clean test
mvn exec:java
```
