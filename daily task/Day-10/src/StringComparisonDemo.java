/**
 * Experiment 3: String Concatenation (+=) vs StringBuilder Demonstration
 *
 * What this program demonstrates:
 * - Why String objects are immutable in Java.
 * - Why using += inside a loop creates many temporary String objects on the Heap.
 * - Why StringBuilder is much faster and more memory-efficient for repeated modifications.
 *
 * How to compile (from project root):
 *   javac -d out src\StringComparisonDemo.java
 *
 * How to run:
 *   java -cp out StringComparisonDemo
 */
public class StringComparisonDemo {

    public static void main(String[] args) {
        System.out.println("=== Experiment 3: String (+=) vs StringBuilder Demo ===");

        // Reasonable iteration count for any standard laptop/desktop
        int iterations = 50_000;
        System.out.println("Number of iterations: " + iterations);

        // ---------------------------------------------------------
        // Approach 1: String concatenation using += inside a loop
        // ---------------------------------------------------------
        // Strings are immutable: every "+=" creates a brand-new String object
        // and copies all previous characters into it.
        long startTimeString = System.nanoTime();

        String text = "";
        for (int i = 0; i < iterations; i++) {
            text += "a";
        }

        long endTimeString = System.nanoTime();
        double stringDurationMs = (endTimeString - startTimeString) / 1_000_000.0;

        // ---------------------------------------------------------
        // Approach 2: StringBuilder using append() inside a loop
        // ---------------------------------------------------------
        // StringBuilder is mutable: it modifies an internal character buffer
        // instead of creating a new String object on every iteration.
        long startTimeBuilder = System.nanoTime();

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            builder.append("a");
        }
        String builderResult = builder.toString();

        long endTimeBuilder = System.nanoTime();
        double builderDurationMs = (endTimeBuilder - startTimeBuilder) / 1_000_000.0;

        // Verify both produced the exact same length string
        System.out.println("\nResult length check:");
        System.out.println("String length        : " + text.length());
        System.out.println("StringBuilder length : " + builderResult.length());

        // Print benchmark results in milliseconds
        System.out.println("\nExecution Time Results:");
        System.out.printf("String (+=) time     : %.3f ms%n", stringDurationMs);
        System.out.printf("StringBuilder time   : %.3f ms%n", builderDurationMs);

        if (builderDurationMs > 0) {
            System.out.printf("Speedup              : StringBuilder was ~%.1fx faster%n",
                    stringDurationMs / builderDurationMs);
        }
    }
}
