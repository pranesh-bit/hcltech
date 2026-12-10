# Student Performance Analytics and Management System

## Project Description
A simple, console-based Core Java application that manages student academic records across three subjects and generates performance analytics using Java 8+ functional programming, the Streams API, `Optional`, immutable collections, and `CompletableFuture`.

## Technologies Used
- Core Java (Java 8+ standard library only — no external frameworks or databases)

## Project Structure
```text
Question-1-Java/
├── src/
│   ├── Student.java
│   └── Main.java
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
- **OOP & Encapsulation (`Student.java`):** Private `final` fields, parameterized constructor, getters, `calculateTotalMarks()`, `calculatePercentage()`, and `toString()`.
- **Unmodifiable Collections:** `Collections.unmodifiableList` and `Collections.unmodifiableMap`.
- **Functional Interfaces & Lambdas:** `Predicate<Student>` for filtering students scoring `> 75%`.
- **Method References:** `Student::calculatePercentage`, `Student::calculateTotalMarks`, `Student::getDepartment`, `System.out::println`, `Collections::unmodifiableList`.
- **Streams API & Collectors:** `filter()`, `mapToDouble()`, `average()`, `max()`, `sorted()`, `Collectors.groupingBy()`, `Collectors.collectingAndThen()`, and `Collectors.summarizingDouble()`.
- **Comparator:** Sorting students by total marks in descending order and finding the highest scorer.
- **Optional:** Safe handling of highest scorer lookup and student ID search when a record is unavailable.
- **CompletableFuture:** Asynchronous generation of the department-wise performance report using `CompletableFuture.supplyAsync()` and `join()`.
