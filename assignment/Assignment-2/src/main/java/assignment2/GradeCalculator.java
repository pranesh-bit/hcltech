package assignment2;

/**
 * Maps numeric marks (0-100) to letter grades using a Java 17 switch expression.
 */
public final class GradeCalculator {

    private GradeCalculator() {
        // Utility class; prevent instantiation.
    }

    /**
     * Converts validated marks (0-100) into a grade (A-F) using a switch expression.
     *
     * @param marks student score between 0 and 100
     * @return letter grade ("A" through "F")
     * @throws IllegalArgumentException if marks are outside 0..100
     */
    public static String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException(
                    "Invalid marks: " + marks + ". Marks must be between 0 and 100.");
        }

        int category = marks / 10;
        return switch (category) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }
}
