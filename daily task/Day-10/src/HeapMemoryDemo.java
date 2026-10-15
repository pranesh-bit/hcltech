import java.util.ArrayList;
import java.util.List;

/**
 * Experiment 2: OutOfMemoryError (Heap Space) Demonstration
 *
 * What this program demonstrates:
 * - How objects are allocated on the JVM Heap.
 * - Why keeping references to objects in a collection prevents Garbage Collection.
 * - What happens when the Heap reaches the maximum limit set by -Xmx.
 *
 * How to compile (from project root):
 *   javac -d out src\HeapMemoryDemo.java
 *
 * How to run with a 64 MB maximum heap limit:
 *   java -cp out -Xmx64m HeapMemoryDemo
 */
public class HeapMemoryDemo {

    public static void main(String[] args) {
        System.out.println("=== Experiment 2: OutOfMemoryError (Heap Space) Demo ===");

        // Runtime lets us inspect the maximum heap size allowed by the JVM (-Xmx)
        long maxHeapMB = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        System.out.println("Configured Max Heap Size (-Xmx): ~" + maxHeapMB + " MB");

        // This list holds strong references to every byte array we create.
        // Because the list stays reachable, the Garbage Collector CANNOT free these arrays.
        List<byte[]> memoryHolder = new ArrayList<>();

        // Allocate 512 KB per step (modest size so we don't allocate huge arrays at once)
        int chunkSizeBytes = 512 * 1024;
        int chunksAllocated = 0;

        try {
            while (true) {
                // Allocate a 512 KB array on the Heap
                byte[] chunk = new byte[chunkSizeBytes];

                // Store the reference in the list so it remains reachable
                memoryHolder.add(chunk);
                chunksAllocated++;

                // Print progress every 20 allocations (~10 MB)
                if (chunksAllocated % 20 == 0) {
                    double allocatedMB = (chunksAllocated * 0.5);
                    System.out.println("Allocated " + chunksAllocated + " chunks (~" + allocatedMB + " MB)");
                }
            }
        } catch (OutOfMemoryError error) {
            // Release the list reference first so the JVM has breathing room to print output
            memoryHolder.clear();

            double totalAllocatedMB = chunksAllocated * 0.5;
            System.out.println("\nCaught OutOfMemoryError!");
            System.out.println("Error message: " + error.getMessage());
            System.out.println("Chunks allocated before crash: " + chunksAllocated + " (~" + totalAllocatedMB + " MB)");
            System.out.println("Why it happened: All objects stayed reachable inside the ArrayList,");
            System.out.println("so Garbage Collection could not reclaim them and the Heap filled up.");
        }
    }
}
