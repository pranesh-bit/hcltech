package assignment2;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Entry point for Assignment 2: Modern Java (8-21) features.
 */
public class Assignment2App {

    public static void main(String[] args) {
        ArrayList<Student> students = StudentData.getSampleStudents();
        StudentAnalyticsService service = new StudentAnalyticsService();

        System.out.println("=== Assignment 2.1: Stream Pipeline Analytics ===");
        long passedCount = service.countPassedStudents(students);
        int highestMark = service.findHighestMark(students).orElse(0);
        double averageMark = service.calculateAverageMark(students).orElse(0.0);

        System.out.println("Total Students        : " + students.size());
        System.out.println("Passed Students Count : " + passedCount);
        System.out.println("Highest Mark          : " + highestMark);
        System.out.printf("Average Mark          : %.2f%n", averageMark);

        List<Student> emptyList = List.of();
        System.out.println("Empty List Check      : passed=" + service.countPassedStudents(emptyList)
                + ", highest=" + service.findHighestMark(emptyList).orElse(0)
                + ", average=" + service.calculateAverageMark(emptyList).orElse(0.0));

        System.out.println();
        System.out.println("=== Assignment 2.2: Optional Student Search ===");
        demonstrateSearch(service, students, 104);
        demonstrateSearch(service, students, 999);

        System.out.println();
        System.out.println("=== Assignment 2.3: Text-Block-Based Report ===");
        System.out.print(service.generateReport(students));

        System.out.println();
        System.out.println("=== Assignment 2.4: Switch Expression Grade Mapping ===");
        int[] sampleMarks = {95, 84, 72, 61, 50, 42};
        for (int marks : sampleMarks) {
            System.out.println("Marks: " + marks + " -> Grade: " + GradeCalculator.calculateGrade(marks));
        }

        int[] invalidMarks = {-5, 105};
        for (int marks : invalidMarks) {
            try {
                GradeCalculator.calculateGrade(marks);
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid marks check (" + marks + "): " + ex.getMessage());
            }
        }
    }

    private static void demonstrateSearch(StudentAnalyticsService service, List<Student> students, int id) {
        Optional<Student> result = service.findStudentById(students, id);

        result.ifPresentOrElse(
                student -> System.out.println("Search ID " + id + " -> Found: " + student),
                () -> System.out.println("Search ID " + id + " -> No student found with ID " + id + ".")
        );

        String fallbackName = result.map(Student::getName).orElse("Unknown Student");
        System.out.println("Search ID " + id + " (orElse fallback) -> " + fallbackName);
    }
}
