package assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Demonstrates Predicate, Function, and Consumer over a Student collection.
 */
public class StudentFilterService {

    public static final int PASSING_MARKS = 50;

    // Predicate<Student>: tests whether a student scored 50 or above.
    private static final Predicate<Student> IS_PASSED =
            student -> student.getMarks() >= PASSING_MARKS;

    // Function<Student, String>: converts a Student object into a readable display String.
    private static final Function<Student, String> TO_DISPLAY_STRING =
            student -> String.format("ID: %d | Name: %-16s | Marks: %3d",
                    student.getId(), student.getName(), student.getMarks());

    /**
     * Filters passed students, converts them to strings, and prints them to the console.
     *
     * @param students collection of students
     */
    public void printPassedStudents(List<Student> students) {
        // Consumer<String>: accepts a formatted string and prints it without returning a value.
        Consumer<String> printLine = System.out::println;
        processPassedStudents(students, printLine);
    }

    /**
     * Executes the Predicate -> Function -> Consumer pipeline with a custom Consumer.
     *
     * @param students collection of students
     * @param consumer Consumer that receives each formatted student string
     */
    public void processPassedStudents(List<Student> students, Consumer<String> consumer) {
        if (students == null || students.isEmpty()) {
            consumer.accept("No student records available.");
            return;
        }

        students.stream()
                .filter(IS_PASSED)
                .map(TO_DISPLAY_STRING)
                .forEach(consumer);
    }
}
