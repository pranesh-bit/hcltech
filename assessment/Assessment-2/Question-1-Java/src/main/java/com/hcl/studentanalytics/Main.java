package com.hcl.studentanalytics;

import com.hcl.studentanalytics.data.StudentData;
import com.hcl.studentanalytics.model.Student;
import com.hcl.studentanalytics.report.PerformanceReport;
import com.hcl.studentanalytics.service.StudentService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Console application entry point for Student Performance Analytics and Management System.
 */
public class Main {

    public static void main(String[] args) {
        StudentService studentService = new StudentService(StudentData.getStudents());
        PerformanceReport performanceReport = new PerformanceReport(studentService);

        printHeader("1. All Student Records");
        List<Student> allStudents = studentService.getAllStudents();
        if (allStudents.isEmpty()) {
            System.out.println("No student records found.");
        } else {
            allStudents.forEach(System.out::println);
        }

        printHeader("2. Students Scoring Above 75%");
        List<Student> distinctionStudents = studentService.getStudentsAbovePercentage(75.0);
        if (distinctionStudents.isEmpty()) {
            System.out.println("No students scored above 75%.");
        } else {
            distinctionStudents.forEach(System.out::println);
        }

        printHeader("3. Average Student Marks");
        double avgTotal = studentService.calculateAverageTotalMarks();
        double avgPercentage = studentService.calculateAveragePercentage();
        System.out.printf("Average Total Marks : %.2f / 300%n", avgTotal);
        System.out.printf("Average Percentage  : %.2f%%%n", avgPercentage);

        printHeader("4. Topper Details");
        Optional<Student> topper = studentService.findTopper();
        topper.ifPresentOrElse(
                student -> System.out.println("Topper -> " + student),
                () -> System.out.println("No topper available because student list is empty."));

        printHeader("5. Students Sorted by Total Marks");
        List<Student> sortedStudents = studentService.getStudentsSortedByTotalMarksDesc();
        sortedStudents.forEach(System.out::println);

        printHeader("6. Department-wise Student Grouping");
        Map<String, List<Student>> groupedByDepartment = studentService.groupByDepartment();
        groupedByDepartment.forEach((department, deptStudents) -> {
            System.out.println("Department: " + department + " (" + deptStudents.size() + " students)");
            deptStudents.forEach(student -> System.out.println("   - " + student));
        });

        printHeader("7. Optional Demonstration");
        int existingId = 104;
        int missingId = 999;

        System.out.println("Searching for Student ID " + existingId + ":");
        studentService.findStudentById(existingId).ifPresentOrElse(
                student -> System.out.println("Found: " + student),
                () -> System.out.println("Student record not found for ID: " + existingId));

        System.out.println("Searching for Student ID " + missingId + ":");
        studentService.findStudentById(missingId).ifPresentOrElse(
                student -> System.out.println("Found: " + student),
                () -> System.out.println("Student record not found for ID: " + missingId));

        printHeader("8. Asynchronous Department-wise Performance Report");
        CompletableFuture<String> reportFuture = performanceReport.generateDepartmentReportAsync();
        String completedReport = reportFuture.join();
        System.out.println(completedReport);
        System.out.println("Asynchronous department-wise performance report completed successfully.");
    }

    private static void printHeader(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }
}
