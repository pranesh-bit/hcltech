package com.hcl.studentanalytics.report;

import com.hcl.studentanalytics.model.Student;
import com.hcl.studentanalytics.service.StudentService;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Generates department-wise academic performance reports asynchronously using {@link CompletableFuture}.
 */
public class PerformanceReport {

    private final StudentService studentService;

    public PerformanceReport(StudentService studentService) {
        if (studentService == null) {
            throw new IllegalArgumentException("StudentService must not be null.");
        }
        this.studentService = studentService;
    }

    public record DepartmentSummary(
            String departmentName,
            int totalStudents,
            double averagePercentage,
            Optional<Student> highestPerformingStudent,
            String performanceSummary
    ) {}

    public List<DepartmentSummary> buildDepartmentSummaries() {
        Map<String, List<Student>> grouped = studentService.groupByDepartment();
        if (grouped.isEmpty()) {
            return List.of();
        }

        List<DepartmentSummary> summaries = new ArrayList<>();
        for (Map.Entry<String, List<Student>> entry : grouped.entrySet()) {
            String department = entry.getKey();
            List<Student> deptStudents = entry.getValue();

            double avgPercentage = deptStudents.stream()
                    .mapToDouble(Student::getPercentage)
                    .average()
                    .orElse(0.0);

            Optional<Student> topStudent = deptStudents.stream()
                    .max(Comparator.comparingDouble(Student::getTotalMarks)
                            .thenComparing(Comparator.comparingInt(Student::getStudentId).reversed()));

            summaries.add(new DepartmentSummary(
                    department,
                    deptStudents.size(),
                    avgPercentage,
                    topStudent,
                    classifyPerformance(avgPercentage)
            ));
        }
        return List.copyOf(summaries);
    }

    private static String classifyPerformance(double averagePercentage) {
        if (averagePercentage >= 85.0) {
            return "Outstanding - Consistently high academic achievement";
        } else if (averagePercentage >= 75.0) {
            return "Very Good - Strong overall department performance";
        } else if (averagePercentage >= 60.0) {
            return "Good - Meets expectations with room to grow";
        } else {
            return "Needs Improvement - Additional academic support recommended";
        }
    }

    public String generateDepartmentReportText() {
        List<DepartmentSummary> summaries = buildDepartmentSummaries();
        if (summaries.isEmpty()) {
            return "No student records available to generate department performance report.";
        }

        StringBuilder report = new StringBuilder();
        for (DepartmentSummary summary : summaries) {
            String topStudentText = summary.highestPerformingStudent()
                    .map(s -> String.format("%s (ID: %d, Total: %.1f/300, %.2f%%)",
                            s.getStudentName(), s.getStudentId(), s.getTotalMarks(), s.getPercentage()))
                    .orElse("N/A");

            report.append(String.format(
                    """
                    ------------------------------------------------------------
                    Department Name           : %s
                    Total Number of Students  : %d
                    Average Percentage        : %.2f%%
                    Highest-Performing Student: %s
                    Performance Summary       : %s
                    """,
                    summary.departmentName(),
                    summary.totalStudents(),
                    summary.averagePercentage(),
                    topStudentText,
                    summary.performanceSummary()
            ));
        }
        report.append("------------------------------------------------------------");
        return report.toString();
    }

    public CompletableFuture<String> generateDepartmentReportAsync() {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("[Async] Generating department-wise report on thread: "
                    + Thread.currentThread().getName());
            return generateDepartmentReportText();
        }).exceptionally(ex -> "Failed to generate department report: " + ex.getMessage());
    }
}
