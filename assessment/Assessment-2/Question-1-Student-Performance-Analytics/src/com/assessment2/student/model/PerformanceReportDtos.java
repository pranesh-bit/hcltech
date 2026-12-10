package com.assessment2.student.model;

import java.util.List;
import java.util.Map;

/**
 * Immutable Java 21 record DTOs for department-wise statistics and async performance reports.
 */
public final class PerformanceReportDtos {

    private PerformanceReportDtos() {}

    public record DepartmentPerformanceStats(
            String department,
            long studentCount,
            double averageTotalMarks,
            double averagePercentage,
            long distinctionCount,
            String topperName,
            double topperTotalMarks
    ) {}

    public record PerformanceReport(
            int totalStudents,
            double overallAverageTotalMarks,
            double overallAveragePercentage,
            Student overallTopper,
            List<Student> distinctionStudents,
            List<Student> rankedToppers,
            Map<String, DepartmentPerformanceStats> departmentReports,
            long generatedDurationMs
    ) {}
}
