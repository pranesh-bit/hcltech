# Student Performance Analytics and Management System

## Project Overview
The **Student Performance Analytics and Management System** is a modular Core Java + Maven console application that manages student academic records across three subjects and generates performance analytics using Modern Java (Java 8–21) functional programming, the Streams API, `Optional`, immutable collections, and `CompletableFuture`.

## Technologies Used
- Java 21
- Apache Maven
- JUnit 5
- Java Collections Framework (`List.of`, `List.copyOf`, `Collections.unmodifiableMap`)
- Functional Interfaces (`Predicate<Student>`) & Lambda Expressions
- Streams API & `Collectors` (`groupingBy`, `toUnmodifiableList`)
- `Optional` & `Comparator`
- `CompletableFuture` (`supplyAsync`, `exceptionally`, `join`)

## Project Structure
```text
Question-1-Java/
├── src/
│   ├── main/java/com/hcl/studentanalytics/
│   │   ├── model/
│   │   │   └── Student.java
│   │   ├── data/
│   │   │   └── StudentData.java
│   │   ├── service/
│   │   │   └── StudentService.java
│   │   ├── report/
│   │   │   └── PerformanceReport.java
│   │   └── Main.java
│   └── test/java/com/hcl/studentanalytics/
│       └── StudentServiceTest.java
├── pom.xml
├── Run-Output.txt
├── README.md
└── .gitignore
```

## Java Concepts Demonstrated

| Concept | Implementation |
|---|---|
| OOP & Encapsulation | `Student.java` private `final` fields, range-validated constructor (`0..100`), `getTotalMarks()`, `getPercentage()`, `toString()` |
| Separation of Concerns | Distinct `model`, `data`, `service`, `report`, and `Main` packages |
| Lambda Expressions & `Predicate` | `Predicate<Student> aboveThreshold = student -> student.getPercentage() > threshold` |
| Method References | `Student::getPercentage`, `Student::getTotalMarks`, `Student::getDepartment`, `System.out::println` |
| Streams API & `Collectors` | `filter()`, `mapToDouble()`, `average()`, `max()`, `sorted()`, `Collectors.groupingBy()` |
| `Comparator` | Descending ranking by total marks with `studentId` tie-breaker |
| `Optional` | Topper lookup and student ID search handling unavailable records |
| Immutable Collections | `List.of()`, `List.copyOf()`, `Collections.unmodifiableMap()` |
| `CompletableFuture` | Asynchronous department-wise performance report (`supplyAsync` + `join`) |

## How to Compile, Test & Run
```powershell
mvn clean test
mvn -q exec:java
```

Saved console output is available in [`Run-Output.txt`](./Run-Output.txt).
