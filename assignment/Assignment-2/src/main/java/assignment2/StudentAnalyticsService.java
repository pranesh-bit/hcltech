package assignment2;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.Collectors;

/**
 * Provides Stream pipeline analytics, Optional lookup, and Text Block reporting.
 */
public class StudentAnalyticsService {

    public static final int PASSING_MARKS = 50;

    /**
     * Counts how many students scored 50 or above.
     *
     * @param students list of students
     * @return count of passed students (0 if null or empty)
     */
    public long countPassedStudents(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }
        return students.stream()
                .filter(student -> student.getMarks() >= PASSING_MARKS)
                .count();
    }

    /**
     * Finds the highest mark using mapToInt() and max().
     *
     * @param students list of students
     * @return OptionalInt with the highest mark, or empty if collection is null/empty
     */
    public OptionalInt findHighestMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalInt.empty();
        }
        return students.stream()
                .mapToInt(Student::getMarks)
                .max();
    }

    /**
     * Calculates the average mark using mapToInt() and average().
     *
     * @param students list of students
     * @return OptionalDouble with the average mark, or empty if collection is null/empty
     */
    public OptionalDouble calculateAverageMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalDouble.empty();
        }
        return students.stream()
                .mapToInt(Student::getMarks)
                .average();
    }

    /**
     * Safely searches for a student by ID, returning Optional.empty() when absent.
     *
     * @param students list of students
     * @param id       student ID to locate
     * @return Optional containing the matching Student if found
     */
    public Optional<Student> findStudentById(List<Student> students, int id) {
        if (students == null || students.isEmpty()) {
            return Optional.empty();
        }
        return students.stream()
                .filter(student -> student.getId() == id)
                .findFirst();
    }

    /**
     * Generates a formatted summary report using Java Text Blocks (""").
     *
     * @param students list of students
     * @return formatted multi-line report
     */
    public String generateReport(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return """
                    ============================================================
                                  STUDENT ANALYTICS REPORT
                    ============================================================
                    No student records found.
                    ============================================================
                    """;
        }

        int totalStudents = students.size();
        long passedCount = countPassedStudents(students);
        long failedCount = totalStudents - passedCount;
        int highestMark = findHighestMark(students).orElse(0);
        double averageMark = calculateAverageMark(students).orElse(0.0);

        String studentRows = students.stream()
                .map(this::formatReportRow)
                .collect(Collectors.joining(System.lineSeparator()));

        return """
                ============================================================
                              STUDENT ANALYTICS REPORT
                ============================================================
                Total Students  : %d
                Passed (>= 50)  : %d
                Failed (< 50)   : %d
                Highest Mark    : %d
                Average Mark    : %.2f
                ------------------------------------------------------------
                ID    Name               Marks   Status   Grade
                ------------------------------------------------------------
                %s
                ============================================================
                """.formatted(
                totalStudents,
                passedCount,
                failedCount,
                highestMark,
                averageMark,
                studentRows
        );
    }

    private String formatReportRow(Student student) {
        String status = student.getMarks() >= PASSING_MARKS ? "PASS" : "FAIL";
        String grade = GradeCalculator.calculateGrade(student.getMarks());
        return String.format("%-5d %-18s %-7d %-8s %s",
                student.getId(), student.getName(), student.getMarks(), status, grade);
    }
}
