import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Console-based Student Performance Analytics and Management System.
 * Demonstrates Java 8+ functional programming, Streams API, Optional,
 * immutable collections, and CompletableFuture.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Add at least 10 student records and wrap in an unmodifiable List
        List<Student> mutableList = new ArrayList<>();
        mutableList.add(new Student(101, "Aarav Sharma", "CSE", 5, 92, 88, 95));
        mutableList.add(new Student(102, "Ananya Iyer", "CSE", 5, 78, 82, 80));
        mutableList.add(new Student(103, "Arjun Mehta", "ECE", 3, 68, 72, 70));
        mutableList.add(new Student(104, "Bhavya Nair", "IT", 7, 94, 91, 89));
        mutableList.add(new Student(105, "Chirag Patel", "MECH", 5, 62, 65, 58));
        mutableList.add(new Student(106, "Divya Menon", "ECE", 3, 85, 89, 84));
        mutableList.add(new Student(107, "Eshan Verma", "CSE", 7, 74, 76, 72));
        mutableList.add(new Student(108, "Farah Khan", "IT", 5, 81, 79, 86));
        mutableList.add(new Student(109, "Gauri Deshmukh", "MECH", 7, 77, 80, 75));
        mutableList.add(new Student(110, "Harsh Vardhan", "ECE", 5, 55, 60, 64));
        mutableList.add(new Student(111, "Ishita Bose", "IT", 3, 90, 93, 96));
        mutableList.add(new Student(112, "Kabir Joshi", "CSE", 3, 88, 84, 90));

        // Collections.unmodifiableList prevents accidental additions/removals downstream
        List<Student> students = Collections.unmodifiableList(mutableList);

        System.out.println("==============================================================================================");
        System.out.println("                    STUDENT PERFORMANCE ANALYTICS AND MANAGEMENT SYSTEM");
        System.out.println("==============================================================================================");

        // 2. Display all student details using a method reference
        System.out.println("\n--- 1. All Student Records (" + students.size() + " Students) ---");
        students.forEach(System.out::println);

        // 3. Predicate and Streams: filter students scoring more than 75%
        // Predicate<Student> defines a reusable boolean condition via lambda expression
        Predicate<Student> scoredAbove75 = student -> student.calculatePercentage() > 75.0;
        List<Student> highScorers = students.stream()
                .filter(scoredAbove75)
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));

        System.out.println("\n--- 2. Students Scoring More Than 75% (Predicate + Streams) ---");
        highScorers.forEach(System.out::println);

        // 4. Average Calculation using stream(), mapToDouble(), and average()
        double averagePercentage = students.stream()
                .mapToDouble(Student::calculatePercentage)
                .average()
                .orElse(0.0);

        System.out.println("\n--- 3. Average Student Percentage (mapToDouble + average) ---");
        System.out.printf("Overall Average Percentage: %.2f%%%n", averagePercentage);

        // 5. Highest Scoring Student using Stream.max(), Comparator, and Optional
        Optional<Student> topper = students.stream()
                .max(Comparator.comparingDouble(Student::calculateTotalMarks));

        System.out.println("\n--- 4. Highest Scoring Student (Stream.max + Comparator + Optional) ---");
        if (topper.isPresent()) {
            double highestTotal = topper.get().calculateTotalMarks();
            students.stream()
                    .filter(s -> Double.compare(s.calculateTotalMarks(), highestTotal) == 0)
                    .forEach(s -> System.out.println("Topper -> " + s));
        } else {
            System.out.println("No student records available.");
        }

        // 6. Department Grouping using Collectors.groupingBy()
        Map<String, List<Student>> studentsByDepartment = Collections.unmodifiableMap(
                students.stream().collect(Collectors.groupingBy(
                        Student::getDepartment,
                        Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList)
                ))
        );

        System.out.println("\n--- 5. Department-Wise Student Grouping (Collectors.groupingBy) ---");
        studentsByDepartment.forEach((dept, deptStudents) -> {
            System.out.println("Department: " + dept + " (" + deptStudents.size() + " students)");
            deptStudents.forEach(s -> System.out.println("  " + s));
        });

        // 7. Sorting students by total marks in descending order using Comparator
        List<Student> sortedByMarksDesc = students.stream()
                .sorted(Comparator.comparingDouble(Student::calculateTotalMarks).reversed())
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));

        System.out.println("\n--- 6. Students Sorted by Total Marks (Descending) ---");
        sortedByMarksDesc.forEach(System.out::println);

        // 8. Optional: search student by student ID and handle unavailable records
        System.out.println("\n--- 7. Student Search by ID (Optional) ---");
        searchAndPrintStudent(students, 104);
        searchAndPrintStudent(students, 999);

        // 9 & 10. Department-Wise Performance Report generated asynchronously using CompletableFuture
        System.out.println("\n--- 8. Async Department-Wise Performance Report (CompletableFuture) ---");
        CompletableFuture<String> reportFuture = CompletableFuture.supplyAsync(
                () -> buildDepartmentReport(students)
        );

        // Wait for asynchronous report generation to complete using join()
        String departmentReport = reportFuture.join();
        System.out.print(departmentReport);
        System.out.println("Asynchronous department-wise performance report generation completed successfully.");
    }

    /**
     * Searches for a student by ID and returns an Optional to avoid null checks.
     */
    private static Optional<Student> findStudentById(List<Student> students, int studentId) {
        return students.stream()
                .filter(student -> student.getStudentId() == studentId)
                .findFirst();
    }

    private static void searchAndPrintStudent(List<Student> students, int studentId) {
        Optional<Student> result = findStudentById(students, studentId);
        if (result.isPresent()) {
            System.out.println("Found student ID " + studentId + ": " + result.get());
        } else {
            System.out.println("Student with ID " + studentId + " was not found.");
        }
    }

    /**
     * Uses Streams and Collectors.summarizingDouble() to compute department count and average percentage.
     */
    private static String buildDepartmentReport(List<Student> students) {
        Map<String, DoubleSummaryStatistics> statsByDepartment = students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        Collectors.summarizingDouble(Student::calculatePercentage)
                ));

        StringBuilder report = new StringBuilder();
        report.append(String.format("%-12s | %-18s | %-18s%n",
                "Department", "Number of Students", "Average Percentage"));
        report.append("----------------------------------------------------------\n");

        statsByDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    DoubleSummaryStatistics stats = entry.getValue();
                    report.append(String.format("%-12s | %-18d | %16.2f%%%n",
                            entry.getKey(), stats.getCount(), stats.getAverage()));
                });

        return report.toString();
    }
}
