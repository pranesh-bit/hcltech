/**
 * Experiment 1: StackOverflowError Demonstration
 *
 * What this program demonstrates:
 * - How the JVM Call Stack stores stack frames for each method call.
 * - What happens when recursion has no stopping condition (base case).
 * - How changing the thread stack size (-Xss) changes the maximum recursion depth.
 *
 * How to compile (from project root):
 *   javac -d out src\StackOverflowDemo.java
 *
 * How to run with different stack sizes:
 *   java -cp out -Xss256k StackOverflowDemo
 *   java -cp out -Xss512k StackOverflowDemo
 *   java -cp out -Xss1m StackOverflowDemo
 */
public class StackOverflowDemo {

    // Tracks how many times the recursive method has been called
    private static int recursionDepth = 0;

    /**
     * A recursive method that calls itself repeatedly without a base case.
     * Every call pushes a new stack frame (holding local variables and return address)
     * onto the JVM call stack until the stack runs out of space.
     */
    public static void recursiveCall(int count) {
        // Local variables inside a method are stored in its stack frame.
        // Adding a few local variables makes each stack frame slightly larger.
        long localVar1 = count;
        long localVar2 = count + 1L;

        recursionDepth = count;

        // Infinite recursion: calls itself again without ever returning
        recursiveCall(count + 1);
    }

    public static void main(String[] args) {
        System.out.println("=== Experiment 1: StackOverflowError Demo ===");
        System.out.println("Starting infinite recursion to fill the JVM Call Stack...");

        try {
            // Start recursion from depth 1
            recursiveCall(1);
        } catch (StackOverflowError error) {
            // Note: In real-world applications, we do NOT catch StackOverflowError;
            // we fix the missing base case. Here we catch it only to inspect the depth.
            System.out.println("\nCaught StackOverflowError!");
            System.out.println("Approximate recursion depth reached: " + recursionDepth);
            System.out.println("Error type: " + error.getClass().getName());
            System.out.println("Why it happened: Each method call added a new stack frame");
            System.out.println("until the thread stack limit (-Xss) was exceeded.");
        }
    }
}
