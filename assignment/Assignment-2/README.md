# Assignment 2 — Modern Java (8–21)

## Objectives
1. Build Stream pipelines to calculate passed student count, highest mark, and average mark with empty-collection safety.
2. Use `Optional<Student>` to safely handle student lookups that may return no result.
3. Generate a formatted report using Java Text Blocks (`"""`) and map marks (`0–100`) to letter grades (`A–F`) using a Java 17 `switch` expression.

## Project Structure
```text
Assignment-2/
├── .gitignore
├── pom.xml
├── README.md
├── ONE-PAGE-EXPLANATION.md
├── sample-output.txt
└── src/
    ├── main/java/assignment2/
    │   ├── Student.java
    │   ├── StudentData.java
    │   ├── GradeCalculator.java
    │   ├── StudentAnalyticsService.java
    │   └── Assignment2App.java
    └── test/java/assignment2/
        └── Assignment2Test.java
```

## How to Build, Test, and Run
```bash
mvn clean test
mvn package
java -jar target/assignment-2-modern-java-1.0.0.jar
```

## Sample Output
```text
=== Assignment 2.1: Stream Pipeline Analytics ===
Total Students        : 12
Passed Students Count : 9
Highest Mark          : 94
Average Mark          : 66.58
Empty List Check      : passed=0, highest=0, average=0.0

=== Assignment 2.2: Optional Student Search ===
Search ID 104 -> Found: Student{id=104, name='Sneha Iyer', marks=64}
Search ID 104 (orElse fallback) -> Sneha Iyer
Search ID 999 -> No student found with ID 999.
Search ID 999 (orElse fallback) -> Unknown Student

=== Assignment 2.3: Text-Block-Based Report ===
============================================================
              STUDENT ANALYTICS REPORT
============================================================
Total Students  : 12
Passed (>= 50)  : 9
Failed (< 50)   : 3
Highest Mark    : 94
Average Mark    : 66.58
------------------------------------------------------------
ID    Name               Marks   Status   Grade
------------------------------------------------------------
101   Aarav Sharma       94      PASS     A
102   Diya Nair          86      PASS     B
103   Rohan Verma        73      PASS     C
104   Sneha Iyer         64      PASS     D
105   Karthik Reddy      55      PASS     E
106   Meera Joshi        42      FAIL     F
107   Vikram Patel       91      PASS     A
108   Ananya Das         35      FAIL     F
109   Siddharth Rao      50      PASS     E
110   Pooja Menon        78      PASS     C
111   Arjun Kulkarni     49      FAIL     F
112   Neha Gupta         82      PASS     B
============================================================

=== Assignment 2.4: Switch Expression Grade Mapping ===
Marks: 95 -> Grade: A
Marks: 84 -> Grade: B
Marks: 72 -> Grade: C
Marks: 61 -> Grade: D
Marks: 50 -> Grade: E
Marks: 42 -> Grade: F
Invalid marks check (-5): Invalid marks: -5. Marks must be between 0 and 100.
Invalid marks check (105): Invalid marks: 105. Marks must be between 0 and 100.
```
