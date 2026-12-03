/**
 * Experiment 4: Garbage Collection and Object Reachability Demonstration
 *
 * What this program demonstrates:
 * - How objects become eligible for Garbage Collection when no live references point to them.
 * - Three common ways objects lose reachability:
 *   1. Setting a reference variable to null.
 *   2. Reassigning a reference variable to a different object.
 *   3. A local reference going out of scope when a method returns.
 * - Calling System.gc() (request only, NOT a guarantee) and viewing logs with -Xlog:gc.
 *
 * How to compile (from project root):
 *   javac -d out src\GarbageCollectionDemo.java
 *
 * How to run with GC logging enabled (Java 9+):
 *   java -cp out -Xlog:gc GarbageCollectionDemo
 */
public class GarbageCollectionDemo {

    // Simple helper class representing an object allocated on the Heap
    static class SampleData {
        private final String label;
        // Small payload (~100 KB) so allocations are noticeable in GC logs
        private final byte[] payload = new byte[100 * 1024];

        SampleData(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public int getSizeKB() {
            return payload.length / 1024;
        }
    }

    /**
     * Creates an object inside a method. Once this method finishes,
     * its stack frame is removed, so the local reference disappears
     * and the object on the Heap becomes unreachable (eligible for GC).
     */
    private static void createTemporaryObject() {
        SampleData temp = new SampleData("Method-Local Object");
        System.out.println("Inside method: created " + temp.getLabel() + " (" + temp.getSizeKB() + " KB)");
    }

    public static void main(String[] args) {
        System.out.println("=== Experiment 4: Garbage Collection & Reachability Demo ===");

        // 1. Nullifying a reference
        SampleData obj1 = new SampleData("Object-1");
        System.out.println("Created: " + obj1.getLabel());
        obj1 = null; // Object-1 is now unreachable and eligible for GC
        System.out.println("Set obj1 = null -> Object-1 is now eligible for GC.");

        // 2. Reassigning a reference
        SampleData obj2 = new SampleData("Object-2");
        System.out.println("Created: " + obj2.getLabel());
        obj2 = new SampleData("Object-3"); // Object-2 loses its only reference
        System.out.println("Reassigned obj2 to Object-3 -> Object-2 is now eligible for GC.");
        System.out.println("Currently reachable: " + obj2.getLabel());

        // 3. Object created inside a method going out of scope
        createTemporaryObject();
        System.out.println("Method finished -> Method-Local Object is now eligible for GC.");

        // 4. Create short-lived objects in a loop so Young Generation fills up
        //    and triggers automatic Minor GC activity visible in -Xlog:gc.
        System.out.println("\nAllocating temporary objects to trigger natural GC activity...");
        for (int i = 1; i <= 500; i++) {
            // Each new object immediately replaces the previous one, leaving old ones unreachable
            SampleData loopObj = new SampleData("Loop-" + i);
            if (i % 250 == 0) {
                System.out.println("Allocated " + i + " temporary objects (latest: " + loopObj.getLabel() + ")");
            }
        }

        // 5. Requesting Garbage Collection explicitly
        // IMPORTANT: System.gc() is ONLY a polite request/suggestion to the JVM.
        // The JVM is free to ignore it or decide when/how to run GC.
        System.out.println("\nCalling System.gc() (request only, not a guarantee)...");
        System.gc();

        System.out.println("Program finished. Check the [gc] log lines printed by -Xlog:gc.");
    }
}
