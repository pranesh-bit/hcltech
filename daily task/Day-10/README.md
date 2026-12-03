# Day 10 — Java Memory Management Practical Project

A beginner-friendly Core Java practical project completed as part of **HCL Training (Day 10)** to explore how the Java Virtual Machine (JVM) manages **Stack**, **Heap**, **Garbage Collection**, **Strings**, and **Integer Caching**.

---

## 1. Project Overview

Understanding how Java allocates, uses, and frees memory helps you write faster, more reliable applications and diagnose runtime errors like `StackOverflowError` and `OutOfMemoryError`. This project includes five practical experiments, a Stack/Heap memory diagram, recorded lab results, and a review of common memory pitfalls.

---

## 2. Learning Objectives

- Understand the difference between **Stack memory** and **Heap memory**.
- Explain what a **Stack Frame** stores during method calls and recursion.
- Control JVM thread stack size (`-Xss`) and maximum heap size (`-Xmx`).
- Explain **object reachability** and eligibility for **Garbage Collection**.
- Interpret **-Xlog:gc** output, including Young GC and Full GC events.
- Compare `String` concatenation (`+=`) vs `StringBuilder` inside loops.
- Understand **Integer caching (`-128` to `127`)** and why `.equals()` should be used instead of `==`.

---

## 3. Concepts Covered

- Heap vs Stack Memory
- Stack Frames vs Heap Objects
- Recursion Depth and `StackOverflowError`
- Heap Exhaustion and `OutOfMemoryError`
- `String` Immutability vs `StringBuilder`
- Garbage Collection Basics & Object Reachability
- Young Generation, Old Generation, Minor GC, Major GC, and Full GC
- Common Java Memory Pitfalls

---

## 4. Tools and Technologies

- **Language:** Core Java (JDK 21 LTS)
- **OS & Terminal:** Windows 10 / 11 Command Prompt
- **Version Control:** Git & GitHub

---

## 5. Prerequisites

Verify that Java and `javac` are installed:

```cmd
java -version
javac -version
```

> **Note:** `-Xlog:gc` requires Java 9 or newer (tested on JDK 21).

---

## 6. Folder Structure

```text
day-10-java-memory-management/
│
├── .gitignore
├── README.md
│
├── src/
│   ├── StackOverflowDemo.java       # Experiment 1: StackOverflowError & -Xss
│   ├── HeapMemoryDemo.java          # Experiment 2: OutOfMemoryError & -Xmx64m
│   ├── StringComparisonDemo.java    # Experiment 3: String (+=) vs StringBuilder
│   ├── GarbageCollectionDemo.java   # Experiment 4: Reachability & -Xlog:gc
│   └── IntegerCacheDemo.java        # Experiment 5: Integer Cache (-128 to 127)
│
├── results/
│   ├── lab-results.md               # Recorded lab results table & detailed logs
│   └── project-review.md            # Review of 4 common Java memory pitfalls
│
└── docs/
    └── stack-heap-diagram.md        # Online shopping placeOrder() Stack & Heap diagram
```

---

## 7. How to Compile (Windows Command Prompt)

From the project root directory:

```cmd
javac -d out src\*.java
```

*(Or compile inside `src\`: `cd src` then `javac *.java`.)*

---

## 8. How to Run Each Experiment

From the project root directory (using `-cp out`):

```cmd
:: Experiment 1: StackOverflowError with different stack sizes
java -cp out -Xss256k StackOverflowDemo
java -cp out -Xss512k StackOverflowDemo
java -cp out -Xss1m StackOverflowDemo

:: Experiment 2: OutOfMemoryError with 64 MB max heap
java -cp out -Xmx64m HeapMemoryDemo

:: Experiment 3: String (+=) vs StringBuilder benchmark
java -cp out StringComparisonDemo

:: Experiment 4: Garbage Collection logging
java -cp out -Xlog:gc GarbageCollectionDemo

:: Experiment 5: Integer Cache (== vs .equals())
java -cp out IntegerCacheDemo
```

*(If you compiled directly inside `src\`, run the commands from `src\` without `-cp out`.)*

---

## 9. Sample Output Examples

> **Note:** Sample outputs below reflect an example run on JDK 21 (Windows). Exact depths, timings, and GC pauses depend on your JVM version, OS, and hardware. See [results/lab-results.md](results/lab-results.md) for the full recorded results.

### Experiment 1 (`-Xss256k` / `-Xss512k` / `-Xss1m`)
```text
=== Experiment 1: StackOverflowError Demo ===
Starting infinite recursion to fill the JVM Call Stack...

Caught StackOverflowError!
Approximate recursion depth reached: 1636
Error type: java.lang.StackOverflowError
```
*(Increasing stack size to `-Xss512k` and `-Xss1m` increased depth to `6440` and `15992` respectively.)*

### Experiment 2 (`-Xmx64m`)
```text
=== Experiment 2: OutOfMemoryError (Heap Space) Demo ===
Configured Max Heap Size (-Xmx): ~64 MB
Allocated 20 chunks (~10.0 MB)
Allocated 40 chunks (~20.0 MB)
Allocated 60 chunks (~30.0 MB)

Caught OutOfMemoryError!
Error message: Java heap space
Chunks allocated before crash: 63 (~31.5 MB)
```

### Experiment 3 (`StringComparisonDemo`)
```text
=== Experiment 3: String (+=) vs StringBuilder Demo ===
Number of iterations: 50000

Result length check:
String length        : 50000
StringBuilder length : 50000

Execution Time Results:
String (+=) time     : 169.501 ms
StringBuilder time   : 1.179 ms
Speedup              : StringBuilder was ~143.8x faster
```

### Experiment 4 (`-Xlog:gc`)
```text
[0.009s][info][gc] Using G1
=== Experiment 4: Garbage Collection & Reachability Demo ===
...
Allocating temporary objects to trigger natural GC activity...
[0.058s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) ... 1.317ms
...
Calling System.gc() (request only, not a guarantee)...
[0.067s][info][gc] GC(1) Pause Full (System.gc()) ... 2.354ms
```

### Experiment 5 (`IntegerCacheDemo`)
```text
=== Experiment 5: Integer Cache == Pitfall Demo ===
a == b      : true
a.equals(b) : true
c == d      : false
c.equals(d) : true
```

---

## 10. Explanation of the Five Experiments

1. **Experiment 1 – StackOverflowError:** Every method invocation creates a stack frame containing local variables, an operand stack and other method execution information. Infinite recursion continuously creates stack frames until the thread stack limit is exceeded. The JVM then throws `StackOverflowError`. Increasing `-Xss` generally allows deeper recursion.

2. **Experiment 2 – OutOfMemoryError:** Java objects and arrays are allocated in heap memory. The program stores allocated byte arrays in an ArrayList, keeping them reachable. When the JVM cannot allocate more heap memory, it throws `OutOfMemoryError: Java heap space`. The `-Xmx64m` option configures the maximum heap size to approximately 64 MB.

3. **Experiment 3 – String vs StringBuilder:** String objects are immutable, meaning their contents cannot be changed after creation. Repeated `+=` operations create new String results and repeatedly copy existing content. StringBuilder is mutable and uses an internal buffer, making it generally more efficient for repeated concatenation.

4. **Experiment 4 – Garbage Collection:** Objects become eligible for garbage collection when they are no longer reachable through live references. Setting a reference to null, reassigning it or allowing a method-local reference to go out of scope can make an object eligible. `System.gc()` requests garbage collection but does not guarantee immediate execution.

5. **Experiment 5 – Integer Cache:** Java caches Integer objects for values from -128 to 127 by default. Autoboxing uses `Integer.valueOf()`. The `==` operator compares object references, while `.equals()` compares numeric values. Always use `.equals()` when comparing Integer values.

## 11. Stack vs Heap Comparison

| Feature         | Stack Memory                                  | Heap Memory                                            |
| --------------- | --------------------------------------------- | ------------------------------------------------------ |
| What is stored? | Method frames, local variables and references | Objects and arrays                                     |
| Access scope    | Each thread has its own JVM stack             | Shared across JVM threads                              |
| Lifetime        | Frames are removed when methods return        | Objects remain until no longer reachable and reclaimed |
| Management      | Automatically managed during method execution | Managed by Garbage Collection                          |
| Configuration   | `-Xss`                                        | `-Xms` and `-Xmx`                                      |
| Common error    | StackOverflowError                            | OutOfMemoryError                                       |

Note: Local variables and object references are described conceptually here. JVM optimizations may change their actual physical representation.

## 12. Garbage Collection Explanation

Many JVM garbage collectors use generational collection based on the observation that many objects have short lifetimes.

- **Young Generation:** Generally contains newly allocated objects. In generational collectors, it includes Eden and survivor areas.
- **Young GC (often called Minor GC):** Collects objects in the young generation.
- **Old Generation:** Holds objects that survive long enough to be promoted.
- **Major GC:** A commonly used but not universally precise term for old-generation collection.
- **Full GC:** A collection involving the entire heap.

### G1 Garbage Collector

The G1 collector divides the heap into regions and uses a combination of young, mixed and full collection activities.

In this practical, the actual output showed:

- `Pause Young`: A young-generation collection.
- `Pause Full (System.gc())`: A full collection associated with the explicit GC request.

The observed GC log does not demonstrate an independent old-generation-only collection.

**Important:** GC terminology and behavior depend on the collector and JVM version. Do not assume Minor GC, Major GC and Full GC always mean the same thing.

## 13. Common Memory Pitfalls & Lab Documents

- **Stack & Heap Business Diagram (`placeOrder()`):** [docs/stack-heap-diagram.md](docs/stack-heap-diagram.md)
- **Common Memory Pitfalls Review:** [results/project-review.md](results/project-review.md)
- **Recorded Lab Results:** [results/lab-results.md](results/lab-results.md)

## 14. Quick Viva Questions and Answers

1. **What is the difference between Stack and Heap?**

   Stack stores method execution frames and local variables for each thread. Heap stores Java objects and arrays and is shared across threads.

2. **Why does increasing -Xss increase recursion depth?**

   A larger thread stack generally provides more space for method frames before StackOverflowError occurs.

3. **Why couldn't Garbage Collection prevent OutOfMemoryError?**

   The ArrayList retained references to the allocated arrays, making them reachable and preventing their reclamation.

4. **Why is StringBuilder faster than String concatenation in loops?**

   String is immutable, while StringBuilder is mutable and can reuse its internal buffer.

5. **Does System.gc() guarantee garbage collection?**

   No. It only requests garbage collection.

6. **Why did 100 == 100 return true for Integer objects?**

   Both references used the same cached Integer object.

7. **Why did 200 == 200 return false?**

   In this experiment, separate Integer objects were created. The == operator compared their references, not their values.

8. **Which method should be used to compare Integer values?**

   Use `.equals()` because it compares the actual numeric values.

## 15. Conclusion

Through these five practical experiments, we learned how JVM thread stack size affects recursion depth, how reachable objects consume heap memory, why StringBuilder is useful for repeated string concatenation, how Garbage Collection handles unreachable objects, and why Integer wrapper values should be compared using `.equals()`. 