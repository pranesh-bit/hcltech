# Student Performance Analytics and Management System

## Project Description
A clean, console-based Core Java application that manages student academic records across three subjects and generates performance analytics using Java 8+ functional programming, the Streams API, `Optional`, unmodifiable collections, and `CompletableFuture`.

## Technologies Used
- Core Java (Java 8+ standard library only — no external frameworks or databases)
- Java Collections Framework (`List`, `Map`, `Collections.unmodifiableList`, `Collections.unmodifiableMap`)
- Functional Interfaces (`Predicate<Student>`) & Lambda Expressions
- Streams API & `Collectors` (`groupingBy`, `summarizingDouble`, `collectingAndThen`)
- `Optional` & `Comparator`
- `CompletableFuture` (`supplyAsync`, `join`)

## Project Structure
```text
Question-1-Java/
├── src/
│   ├── Student.java
│   └── Main.java
├── Run-Output.txt
├── README.md
└── .gitignore
```

## Java Version Requirements
- Java 8 or above (verified compiling with `--release 8` and running cleanly on JVM).

## How to Compile and Run
From inside the `Question-1-Java/` directory:

```bash
javac -d out src/Student.java src/Main.java
java -cp out Main
```

## Java Concepts Implemented

| Concept | Implementation |
|---|---|
| OOP & Encapsulation | `Student.java` private `final` fields, validated constructor, getters, `calculateTotalMarks()`, `calculatePercentage()`, `toString()` |
| Unmodifiable Collections | `Collections.unmodifiableList`, `Collections.unmodifiableMap` |
| Lambda Expressions & `Predicate` | `Predicate<Student> scoredAbove75 = student -> student.calculatePercentage() > 75.0` |
| Method References | `Student::calculatePercentage`, `Student::calculateTotalMarks`, `Student::getDepartment`, `System.out::println`, `Collections::unmodifiableList` |
| Streams API | `filter()`, `mapToDouble()`, `average()`, `max()`, `sorted()` |
| `Collectors` | `Collectors.groupingBy()`, `Collectors.collectingAndThen()`, `Collectors.summarizingDouble()` |
| `Comparator` | Descending sort by total marks (`Comparator.comparingDouble(Student::calculateTotalMarks).reversed()`) |
| `Optional` | Highest scorer lookup (`Stream.max()`) and student search by ID handling unavailable records |
| `CompletableFuture` | Asynchronous department-wise performance report using `CompletableFuture.supplyAsync()` and `join()` |

## Expected Output Sections
1. All Student Records (12 Students)
2. Students Scoring More Than 75% (`Predicate` + Streams)
3. Overall Average Student Percentage (`mapToDouble` + `average`)
4. Highest Scoring Student (`Stream.max` + `Comparator` + `Optional`)
5. Department-Wise Student Grouping (`Collectors.groupingBy`)
6. Students Sorted by Total Marks Descending (`Comparator`)
7. Student Search by ID (`Optional`)
8. Asynchronous Department-Wise Performance Report (`CompletableFuture`)

Saved console output is available in [`Run-Output.txt`](./Run-Output.txt).
