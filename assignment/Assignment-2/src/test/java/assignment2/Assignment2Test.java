package assignment2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Assignment 2 Modern Java features.
 */
class Assignment2Test {

    private ArrayList<Student> students;
    private StudentAnalyticsService service;

    @BeforeEach
    void setUp() {
        students = StudentData.getSampleStudents();
        service = new StudentAnalyticsService();
    }

    @Test
    void streamPipelineShouldCalculatePassedCountHighestAndAverage() {
        assertEquals(9, service.countPassedStudents(students));
        assertEquals(94, service.findHighestMark(students).orElse(-1));
        assertEquals(66.58, service.calculateAverageMark(students).orElse(0.0), 0.01);
    }

    @Test
    void streamPipelineShouldHandleEmptyAndNullListsSafely() {
        List<Student> empty = List.of();
        assertEquals(0, service.countPassedStudents(empty));
        assertTrue(service.findHighestMark(empty).isEmpty());
        assertTrue(service.calculateAverageMark(empty).isEmpty());

        assertEquals(0, service.countPassedStudents(null));
        assertTrue(service.findHighestMark(null).isEmpty());
        assertTrue(service.calculateAverageMark(null).isEmpty());
    }

    @Test
    void optionalSearchShouldHandleExistingAndMissingIds() {
        Optional<Student> found = service.findStudentById(students, 104);
        assertTrue(found.isPresent());
        assertEquals("Sneha Iyer", found.orElseThrow().getName());

        Optional<Student> missing = service.findStudentById(students, 999);
        assertFalse(missing.isPresent());
        assertEquals("Unknown", missing.map(Student::getName).orElse("Unknown"));
    }

    @Test
    void textBlockReportShouldContainSummaryAndStudentGrades() {
        String report = service.generateReport(students);

        assertTrue(report.contains("STUDENT ANALYTICS REPORT"));
        assertTrue(report.contains("Total Students  : 12"));
        assertTrue(report.contains("Passed (>= 50)  : 9"));
        assertTrue(report.contains("Failed (< 50)   : 3"));
        assertTrue(report.contains("Highest Mark    : 94"));
        assertTrue(report.contains("Average Mark    : 66.58"));
        assertTrue(report.contains("Aarav Sharma"));
        assertTrue(report.contains("Ananya Das"));
    }

    @Test
    void switchExpressionShouldMapAllSixGrades() {
        assertEquals("A", GradeCalculator.calculateGrade(100));
        assertEquals("A", GradeCalculator.calculateGrade(90));
        assertEquals("B", GradeCalculator.calculateGrade(89));
        assertEquals("B", GradeCalculator.calculateGrade(80));
        assertEquals("C", GradeCalculator.calculateGrade(79));
        assertEquals("C", GradeCalculator.calculateGrade(70));
        assertEquals("D", GradeCalculator.calculateGrade(69));
        assertEquals("D", GradeCalculator.calculateGrade(60));
        assertEquals("E", GradeCalculator.calculateGrade(59));
        assertEquals("E", GradeCalculator.calculateGrade(50));
        assertEquals("F", GradeCalculator.calculateGrade(49));
        assertEquals("F", GradeCalculator.calculateGrade(0));
    }

    @Test
    void switchExpressionShouldRejectInvalidMarks() {
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.calculateGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.calculateGrade(101));
    }
}
