# Day 10 — Java Memory Management Lab Results

**Environment:** JDK 21 / Windows

## Summary Lab Results Table

| Experiment | Command Used | Expected Observation | Actual Result | Explanation |
|------------|--------------|---------------------|---------------|-------------|
| StackOverflowError | `java -Xss256k StackOverflowDemo`<br>`java -Xss512k StackOverflowDemo`<br>`java -Xss1m StackOverflowDemo` | Different recursion depths for different `-Xss` sizes | `-Xss256k`: `1,636`<br>`-Xss512k`: `6,440`<br>`-Xss1m`: `15,992` | Each recursive call pushes a stack frame onto the thread's call stack. Increasing `-Xss` increases stack capacity, allowing deeper recursion before `StackOverflowError`. |
| OutOfMemoryError | `java -Xmx64m HeapMemoryDemo` | Heap memory exhaustion | `63` chunks allocated (`~31.5 MB`); `java.lang.OutOfMemoryError: Java heap space` caught | `-Xmx64m` limits the maximum Heap size to ~64 MB. Because allocated objects stay reachable in the `ArrayList`, GC cannot reclaim them and Heap memory runs out. |
| String vs StringBuilder | `java StringComparisonDemo` | Compare execution times for 50,000 iterations | `String (+=)`: `169.501 ms`<br>`StringBuilder`: `1.179 ms`<br>Speedup: `~143.8x` | `String` is immutable, so `+=` creates a new `String` and copies characters on each iteration. `StringBuilder` modifies an internal buffer in place. |
| Garbage Collection | `java -Xlog:gc GarbageCollectionDemo` | GC log output | Collector: `G1`<br>Young GC pause: `1.317 ms`<br>Full GC pause: `2.354 ms` | Unreachable objects (nullified, reassigned, or out of scope) become eligible for GC. `-Xlog:gc` logs Young GC and Full GC (`System.gc()`) events. |
| Integer Cache | `java IntegerCacheDemo` | Different `==` results inside vs outside cache range | `100 == 100`: `true`<br>`200 == 200`: `false`<br>Both `.equals()`: `true` | Java caches `Integer` values from `-128` to `127`. `==` compares object references, whereas `.equals()` compares actual numeric values. |

---

## Detailed Experiment Logs

### Experiment 1: StackOverflowError

**Objective:** To understand how JVM thread stack size affects recursion depth.

**Commands executed:**
1. `java -Xss256k StackOverflowDemo`
2. `java -Xss512k StackOverflowDemo`
3. `java -Xss1m StackOverflowDemo`

**Actual Results:**

| Stack Size | Recursion Depth | Result |
|---|---:|---|
| 256 KB | 1,636 | StackOverflowError |
| 512 KB | 6,440 | StackOverflowError |
| 1 MB | 15,992 | StackOverflowError |

**Observation:**

When the thread stack size increased, the recursion depth also increased. Each recursive method call created a new stack frame, consuming stack memory. Eventually, the stack limit was reached and Java threw StackOverflowError.

**Conclusion:**

Increasing the JVM thread stack size generally allows more recursive method calls before StackOverflowError occurs.


### Experiment 2: OutOfMemoryError

**Objective:** To demonstrate heap memory exhaustion using a limited JVM heap size.

**Command executed:**

`java -Xmx64m HeapMemoryDemo`

**Actual Results:**

- Maximum heap configured: Approximately 64 MB.
- Chunks allocated before OutOfMemoryError: 63.
- Approximate allocated memory: 31.5 MB.
- Error: `java.lang.OutOfMemoryError: Java heap space`.

**Observation:**

The program continuously allocated objects and stored them in an ArrayList. Since the objects remained reachable through the ArrayList, Garbage Collection could not reclaim them. Eventually, the JVM could not allocate more heap memory.

**Conclusion:**

OutOfMemoryError occurs when the JVM cannot allocate an object because sufficient heap memory is unavailable. The `-Xmx64m` option limits the maximum Java heap size to approximately 64 MB.

### Experiment 3: String vs StringBuilder

**Objective:** To compare the execution time of String concatenation and StringBuilder.

**Command executed:**

`java StringComparisonDemo`

**Actual Results:**

- Number of iterations: 50,000
- String final length: 50,000
- StringBuilder final length: 50,000
- String (+=) execution time: 169.501 ms
- StringBuilder execution time: 1.179 ms
- Observed speedup: Approximately 143.8 times.

**Observation:**

Both approaches produced the same final string length. However, StringBuilder completed the operation much faster than String concatenation.

**Conclusion:**

String is immutable, so repeated concatenation creates additional String objects. StringBuilder is mutable and more efficient for repeated string modifications inside loops.

### Experiment 4: Garbage Collection and Reachability

**Objective:** To understand object reachability and observe JVM Garbage Collection logs.

**Command executed:**

`java -Xlog:gc GarbageCollectionDemo`

**Actual Results:**

- Garbage Collector: G1
- Young GC observed: Yes
- Full GC observed: Yes
- Young GC pause: 1.317 ms
- Full GC pause: 2.354 ms
- Objects made eligible for GC: Object-1, Object-2 and Method-Local Object.

**Observation:**

When object references were set to null, reassigned or went out of method scope, the objects became eligible for garbage collection, assuming no other references existed.

The GC log showed a Young GC event and a Full GC event. The program also demonstrated that System.gc() requests garbage collection but does not guarantee it.

**Conclusion:**

Garbage Collection automatically manages heap memory by reclaiming memory occupied by unreachable objects. Object eligibility and actual garbage collection are two different things.

### Experiment 5: Integer Cache == Pitfall

**Objective:** To understand Integer caching and the difference between == and .equals().

**Command executed:**

`java IntegerCacheDemo`

**Actual Results:**

| Comparison | Output |
|---|---|
| a == b (100) | true |
| a.equals(b) | true |
| c == d (200) | false |
| c.equals(d) | true |
| -128 == -128 | true |
| 127 == 127 | true |
| -129 == -129 | false |
| 128 == 128 | false |

**Observation:**

Java caches Integer objects in the default range of -128 to 127. Therefore, comparing two cached Integer references using == can return true. For values outside this range, separate boxing operations normally create different objects.

The .equals() method compares the actual numeric values and returns true when the values are equal.

**Conclusion:**

The == operator compares object references, whereas .equals() compares values. Always use .equals() when comparing Integer wrapper values.