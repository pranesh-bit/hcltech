# Day 10 — Project Review: Common Java Memory Pitfalls

This document reviews four common memory and resource management pitfalls in Core Java, why they occur, and how to fix them cleanly.

---

## 1. Growing Static Collections (Memory Leak)

### Problem
Using a `static` `List`, `Map`, or `Set` to store temporary data or caches without ever removing old entries.

### Example Code (Bad Practice)
```java
import java.util.ArrayList;
import java.util.List;

public class SessionCacheLeak {
    // Static fields belong to the Class and stay alive as long as the JVM runs
    private static final List<byte[]> cachedPayloads = new ArrayList<>();

    public void processRequest() {
        // Every request adds 1 MB and never removes it
        cachedPayloads.add(new byte[1024 * 1024]);
    }
}
```

### Why It Is a Memory Issue
- `static` variables are **GC Roots**. Anything reachable from a `static` collection stays alive for the **entire lifetime of the application**.
- Even if a user logs out or a request finishes, the Garbage Collector **cannot reclaim** those objects, eventually causing `OutOfMemoryError: Java heap space`.

### Recommended Solution
- Avoid storing unbounded data in `static` collections; keep data scoped to local method variables when possible.
- If caching is truly needed, remove entries when finished (`clear()` / `remove()`), use bounded caches (with a maximum size or eviction policy), or use `WeakHashMap` where appropriate.

```java
public void processRequestSafe() {
    // Local variable lives only during this method call and becomes GC-eligible afterward
    byte[] payload = new byte[1024 * 1024];
    // Process payload...
}
```

---

## 2. Unclosed Resources (Files, Streams, Database Connections)

### Problem
Opening files, `Scanner`, `InputStream`, `BufferedReader`, or JDBC `Connection` objects and forgetting to close them—or failing to close them when an exception is thrown.

### Example Code (Bad Practice)
```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class UnclosedFileExample {
    public static void readFirstLine(String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        System.out.println(reader.readLine());
        // If an exception occurs above, or if close() is forgotten,
        // the OS file handle and native buffers remain leaked!
    }
}
```

### Why It Is a Memory or Resource Issue
- File handles, sockets, and database connections consume **operating system resources** and native memory outside the normal Java Heap.
- Leaving them open causes **resource exhaustion** (for example, `"Too many open files"` or database connection pool timeouts), even when Heap memory looks fine.

### Recommended Solution
Always use **`try-with-resources`** (available since Java 7) for any class that implements `AutoCloseable`. Java automatically closes the resource even if an exception occurs.

```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class SafeFileExample {
    public static void readFirstLine(String path) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            System.out.println(reader.readLine());
        } // reader.close() is called automatically here
    }
}
```

---

## 3. String Concatenation Inside Loops (`+=`)

### Problem
Building a large string by using `+=` inside a `for` or `while` loop.

### Example Code (Bad Practice)
```java
String report = "";
for (int i = 0; i < 50_000; i++) {
    report += i + ","; // Creates a new String object on every single iteration!
}
```

### Why It Is a Memory or Resource Issue
- `String` in Java is **immutable** (its contents cannot change after creation).
- Each `+=` allocates a brand-new `String` object on the Heap and copies all previous characters into it.
- In a loop of $N$ iterations, this causes $O(N^2)$ character copying and floods the **Young Generation** with short-lived garbage objects, triggering extra Garbage Collection pauses and wasting CPU time.

### Recommended Solution
Use **`StringBuilder`** (or `StringBuffer` only when thread safety across multiple threads is required):

```java
StringBuilder report = new StringBuilder();
for (int i = 0; i < 50_000; i++) {
    report.append(i).append(",");
}
String finalReport = report.toString();
```

---

## 4. Integer Cache (`==` Pitfall with Wrapper Classes)

### Problem
Using `==` instead of `.equals()` to compare two `Integer` (or `Long`, `Short`, `Byte`) wrapper objects.

### Example Code (Bad Practice)
```java
Integer price1 = 100;
Integer price2 = 100;
System.out.println(price1 == price2); // true (misleading! works only due to caching)

Integer total1 = 200;
Integer total2 = 200;
System.out.println(total1 == total2); // false! (bug in real business logic)
```

### Why It Is a Memory or Resource Issue (and Logic Bug)
- To save Heap memory on frequently used small numbers, Java caches `Integer` instances in the range **`-128` to `127`** (via `Integer.valueOf()`).
- Because `==` checks **whether two references point to the exact same Heap address**, small numbers (`100`) pass `==` by accident, while numbers outside the cache (`200`) fail `==` because two separate Heap objects were allocated.
- This creates subtle bugs that pass small unit tests (with numbers like `1` or `10`) and fail in production (with IDs or amounts like `500`).

### Recommended Solution
Always use **`.equals()`** (or `Objects.equals(a, b)` when values might be `null`) to compare wrapper objects:

```java
import java.util.Objects;

Integer total1 = 200;
Integer total2 = 200;

System.out.println(total1.equals(total2));         // true
System.out.println(Objects.equals(total1, total2)); // true (and null-safe!)
```

---

## Summary Takeaway
Good Java memory management means:
1. Keep object lifetimes as short as possible (avoid accidental `static` retention).
2. Close external resources deterministically with `try-with-resources`.
3. Use mutable builders (`StringBuilder`) for repeated string construction.
4. Compare object values with `.equals()`, never `==`.
