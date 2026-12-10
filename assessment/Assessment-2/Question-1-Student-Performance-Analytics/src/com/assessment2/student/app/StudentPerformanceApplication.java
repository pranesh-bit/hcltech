package com.assessment2.student.app;

import com.assessment2.student.exception.StudentNotFoundException;
import com.assessment2.student.model.PerformanceReportDtos.DepartmentPerformanceStats;
import com.assessment2.student.model.PerformanceReportDtos.PerformanceReport;
import com.assessment2.student.model.Student;
import com.assessment2.student.service.StudentPerformanceService;

import java.util.List;
import java.util.Map;

/**
 * Console application demonstrating Student Performance Analytics (Assessment 2 — Question 1).
 */
public class StudentPerformanceApplication {

    public static void main(String[] args) {
        StudentPerformanceService service = new StudentPerformanceService();
        service.addStudents(StudentPerformanceService.DEFAULT_STUDENTS_SUPPLIER.get());

        System.out.println("====================================================================================");
        System.out.println("   Assessment 2 (Q1) :: Student Performance Analytics & Management System");
        System.out.println("====================================================================================");

        System.out.println("\n--- 1. All Student Records (" + service.getAllStudents().size() + " Students) ---");
        service.displayAllStudents(System.out::println);

        System.out.println("\n--- 2. Students Scoring > 75% (Predicate + Streams) ---");
        List<Student> distinctionHolders = service.findStudentsAbove75Percent();
        distinctionHolders.forEach(System.out::println);

        System.out.printf("%n--- 3. Overall Averages (mapToDouble + average) ---%n");
        System.out.printf("Average Total Marks : %.2f / 300.00%n", service.calculateAverageTotalMarks());
        System.out.printf("Average Percentage  : %.2f%%%n", service.calculateAveragePercentage());

        System.out.println("\n--- 4. Top Scoring Student (Optional) ---");
        service.findTopScoringStudent().ifPresent(System.out::println);

        System.out.println("\n--- 5. Sorted Students / Toppers Ranking (Comparator) ---");
        List<Student> ranked = service.sortStudentsByTotalMarksDesc();
        for (int i = 0; i < ranked.size(); i++) {
            System.out.printf("  Rank #%-2d -> %s%n", i + 1, ranked.get(i));
        }

        System.out.println("\n--- 6. Department-Wise Grouping (Collectors.groupingBy) ---");
        Map<String, List<Student>> grouped = service.groupStudentsByDepartment();
        grouped.forEach((dept, list) ->
                System.out.println("  " + dept + " (" + list.size() + "): "
                        + list.stream().map(Student::getStudentName).toList()));

        System.out.println("\n--- 7. Optional Unavailable Student Handling ---");
        System.out.println("  Lookup STU-104: " + service.findStudentById("STU-104").map(Student::getStudentName).orElse("N/A"));
        try {
            service.getStudentOrThrow("STU-999");
        } catch (StudentNotFoundException ex) {
            System.out.println("  Handled Missing Student: " + ex.getMessage());
        }

        System.out.println("\n--- 8. Async Performance Report (CompletableFuture) ---");
        PerformanceReport report = service.generatePerformanceReportAsync().join();
        System.out.printf("  Generated Async Report for %d students in %d ms | Topper: %s (%.2f)%n",
                report.totalStudents(),
                report.generatedDurationMs(),
                report.overallTopper().getStudentName(),
                report.overallTopper().getTotalMarks());
        System.out.println("  Department-Wise Statistics:");
        for (DepartmentPerformanceStats stats : report.departmentReports().values()) {
            System.out.printf("    %-5s | Count: %d | Avg Total: %6.2f | Avg %%: %5.2f%% | >75%%: %d | Topper: %s (%.1f)%n",
                    stats.department(),
                    stats.studentCount(),
                    stats.averageTotalMarks(),
                    stats.averagePercentage(),
                    stats.distinctionCount(),
                    stats.topperName(),
                    stats.topperTotalMarks());
        }
    }
}
