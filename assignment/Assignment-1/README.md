# Assignment 1 — Functional Interfaces and Collections (Java 17)

## Objectives
1. Create a `Student` class with student ID, name, and marks, and store at least 10 students in an `ArrayList<Student>`.
2. Use `Predicate<Student>` to filter students scoring `50` or above, `Function<Student, String>` to convert each student into a display string, and `Consumer<String>` to print the result.

## Project Structure
```text
Assignment-1/
├── .gitignore
├── pom.xml
├── README.md
├── ONE-PAGE-EXPLANATION.md
├── sample-output.txt
└── src/
    ├── main/java/assignment1/
    │   ├── Student.java
    │   ├── StudentData.java
    │   ├── StudentFilterService.java
    │   └── Assignment1App.java
    └── test/java/assignment1/
        └── Assignment1Test.java
```

## How to Build, Test, and Run
```bash
mvn clean test
mvn package
java -jar target/assignment-1-functional-interfaces-1.0.0.jar
```

## Sample Output
```text
=== Assignment 1: Functional Interfaces & Collections ===
Total students in ArrayList: 12

All Students:
Student{id=101, name='Aarav Sharma', marks=94}
Student{id=102, name='Diya Nair', marks=86}
Student{id=103, name='Rohan Verma', marks=73}
Student{id=104, name='Sneha Iyer', marks=64}
Student{id=105, name='Karthik Reddy', marks=55}
Student{id=106, name='Meera Joshi', marks=42}
Student{id=107, name='Vikram Patel', marks=91}
Student{id=108, name='Ananya Das', marks=35}
Student{id=109, name='Siddharth Rao', marks=50}
Student{id=110, name='Pooja Menon', marks=78}
Student{id=111, name='Arjun Kulkarni', marks=49}
Student{id=112, name='Neha Gupta', marks=82}

Passed Students (marks >= 50 via Predicate -> Function -> Consumer):
ID: 101 | Name: Aarav Sharma     | Marks:  94
ID: 102 | Name: Diya Nair        | Marks:  86
ID: 103 | Name: Rohan Verma      | Marks:  73
ID: 104 | Name: Sneha Iyer       | Marks:  64
ID: 105 | Name: Karthik Reddy    | Marks:  55
ID: 107 | Name: Vikram Patel     | Marks:  91
ID: 109 | Name: Siddharth Rao    | Marks:  50
ID: 110 | Name: Pooja Menon      | Marks:  78
ID: 112 | Name: Neha Gupta       | Marks:  82
```
