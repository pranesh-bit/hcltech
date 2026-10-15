/**
 * Experiment 5: Integer Cache and '==' vs '.equals()' Pitfall Demonstration
 *
 * What this program demonstrates:
 * - Java's Integer Cache (default range: -128 to 127).
 * - Why '==' compares memory references (object identity), NOT numeric values.
 * - Why 'a == b' returns true for 100, while 'c == d' returns false for 200.
 * - Why '.equals()' should ALWAYS be used to compare wrapper object values.
 *
 * How to compile (from project root):
 *   javac -d out src\IntegerCacheDemo.java
 *
 * How to run:
 *   java -cp out IntegerCacheDemo
 */
public class IntegerCacheDemo {

    public static void main(String[] args) {
        System.out.println("=== Experiment 5: Integer Cache == Pitfall Demo ===");

        // Values inside the Integer Cache range (-128 to 127)
        // Autoboxing calls Integer.valueOf(100), which returns the SAME cached object
        Integer a = 100;
        Integer b = 100;

        // Values outside the Integer Cache range (-128 to 127)
        // Autoboxing calls Integer.valueOf(200), which creates TWO separate Integer objects
        Integer c = 200;
        Integer d = 200;

        System.out.println("--- Comparing values inside cache range (-128 to 127) ---");
        System.out.println("a = " + a + ", b = " + b);
        System.out.println("a == b      : " + (a == b) + "  (true because both point to the same cached object)");
        System.out.println("a.equals(b) : " + a.equals(b) + "  (true because values are equal)");

        System.out.println("\n--- Comparing values outside cache range (-128 to 127) ---");
        System.out.println("c = " + c + ", d = " + d);
        System.out.println("c == d      : " + (c == d) + " (false because they are two different objects in Heap)");
        System.out.println("c.equals(d) : " + c.equals(d) + "  (true because numeric values are equal)");

        // Boundary check to clearly demonstrate the exact -128 to 127 cache range
        System.out.println("\n--- Cache Boundary Check (-128 to 127) ---");
        Integer minCached1 = -128;
        Integer minCached2 = -128;
        Integer maxCached1 = 127;
        Integer maxCached2 = 127;
        Integer belowMin1 = -129;
        Integer belowMin2 = -129;
        Integer aboveMax1 = 128;
        Integer aboveMax2 = 128;

        System.out.println("-128 == -128 : " + (minCached1 == minCached2) + " (inside cache)");
        System.out.println(" 127 ==  127 : " + (maxCached1 == maxCached2) + " (inside cache)");
        System.out.println("-129 == -129 : " + (belowMin1 == belowMin2) + " (outside cache)");
        System.out.println(" 128 ==  128 : " + (aboveMax1 == aboveMax2) + " (outside cache)");

        System.out.println("\nKey Takeaway: Always use .equals() when comparing Integer (or any wrapper) values!");
    }
}
