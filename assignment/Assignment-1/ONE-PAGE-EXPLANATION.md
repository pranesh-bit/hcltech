# One-Page Explanation — Assignment 1 (Functional Interfaces & Collections)

This assignment demonstrates how Java functional interfaces (`Predicate`, `Function`, `Consumer`) work together inside a Stream pipeline over an `ArrayList<Student>`.

## 1. Student Model & Collection
- `Student.java` defines an immutable class with `id`, `name`, `marks` (validated `0–100`), getters, and `toString()`.
- `StudentData.java` stores **12 realistic students** in an `ArrayList<Student>`, including both passing (`>= 50`) and failing (`< 50`) scores plus boundary values (`49` and `50`).

## 2. Functional Interfaces Used (`java.util.function`)
- **`Predicate<Student>` (Condition Check):** Takes a `Student` and returns a `boolean`. In `StudentFilterService`, `student -> student.getMarks() >= 50` decides whether a student passed. Used inside `.filter(...)`, it keeps only the `9` passed students.
- **`Function<Student, String>` (Transformation):** Takes a `Student` and returns a formatted `String` (`ID: 101 | Name: Aarav Sharma | Marks: 94`). Used inside `.map(...)`, it converts each filtered `Student` object into printable text.
- **`Consumer<String>` (Action):** Takes a `String` and performs a side effect (`System.out::println`) without returning a value. Used inside `.forEach(...)`, it prints every converted student string to the console.

## 3. How the Stream Pipeline Works
```text
ArrayList<Student> -> stream() -> filter(Predicate) -> map(Function) -> forEach(Consumer)
```
- The original `ArrayList` is never modified.
- `filter()` and `map()` are **lazy intermediate operations**; `forEach()` is the **terminal operation** that runs the pipeline and prints the 9 passing students.
