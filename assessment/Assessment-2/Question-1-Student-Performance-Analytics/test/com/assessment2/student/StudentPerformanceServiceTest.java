package com.assessment2.student;

import com.assessment2.student.exception.StudentNotFoundException;
import com.assessment2.student.model.PerformanceReportDtos.DepartmentPerformanceStats;
import com.assessment2.student.model.PerformanceReportDtos.PerformanceReport;
import com.assessment2.student.model.Student;
import com.assessment2.student.service.StudentPerformanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StudentPerformanceServiceTest {

    private StudentPerformanceService service;

    @BeforeEach
    void setUp() {
        service = new StudentPerformanceService();
        service.addStudents(StudentPerformanceService.DEFAULT_STUDENTS_SUPPLIER.get());
    }

    @Test
    void containsAtLeast10StudentRecordsAndEnforcesImmutability() {
        List<Student> all = service.getAllStudents();
        assertTrue(all.size() >= 10);
        assertThrows(UnsupportedOperationException.class, () -> all.add(all.get(0)));
        assertThrows(UnsupportedOperationException.class, () -> all.get(0).getAllSubjectMarks().add(100.0));
    }

    @Test
    void filtersAbove75PercentCalculatesAveragesAndFindsTopper() {
        List<Student> above75 = service.findStudentsAbove75Percent();
        assertEquals(8, above75.size());
        assertTrue(above75.stream().allMatch(s -> s.getPercentage() > 75.0));

        double expectedAvgTotal = service.getAllStudents().stream()
                .mapToDouble(Student::getTotalMarks)
                .average()
                .orElseThrow();
        assertEquals(expectedAvgTotal, service.calculateAverageTotalMarks(), 0.001);

        Student topper = service.findTopScoringStudent().orElseThrow();
        assertEquals("STU-111", topper.getStudentId());
        assertEquals(279.0, topper.getTotalMarks(), 0.01);
    }

    @Test
    void groupsByDepartmentAndSortsByTotalMarksDescending() {
        Map<String, List<Student>> grouped = service.groupStudentsByDepartment();
        assertEquals(4, grouped.size());
        assertEquals(4, grouped.get("CSE").size());
        assertEquals(3, grouped.get("ECE").size());
        assertEquals(3, grouped.get("IT").size());
        assertEquals(2, grouped.get("MECH").size());
        assertThrows(UnsupportedOperationException.class, () -> grouped.put("BIO", List.of()));

        List<Student> sorted = service.sortStudentsByTotalMarksDesc();
        assertEquals("STU-111", sorted.get(0).getStudentId());
        assertEquals("STU-110", sorted.get(sorted.size() - 1).getStudentId());
    }

    @Test
    void optionalHandlesMissingStudentsCleanly() {
        assertTrue(service.findStudentById("STU-101").isPresent());
        assertTrue(service.findStudentById("STU-999").isEmpty());
        assertThrows(StudentNotFoundException.class, () -> service.getStudentOrThrow("STU-999"));
    }

    @Test
    void completableFutureGeneratesAsyncDepartmentPerformanceReport() {
        PerformanceReport report = service.generatePerformanceReportAsync().join();
        assertEquals(12, report.totalStudents());
        assertEquals(8, report.distinctionStudents().size());
        assertEquals("Ishita Bose", report.overallTopper().getStudentName());

        DepartmentPerformanceStats cse = report.departmentReports().get("CSE");
        assertNotNull(cse);
        assertEquals(4, cse.studentCount());
        assertEquals("Aarav Sharma", cse.topperName());
        assertEquals(275.0, cse.topperTotalMarks(), 0.01);
    }
}
