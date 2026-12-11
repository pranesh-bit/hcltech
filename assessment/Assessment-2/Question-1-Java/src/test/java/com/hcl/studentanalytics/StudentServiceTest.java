package com.hcl.studentanalytics;

import com.hcl.studentanalytics.data.StudentData;
import com.hcl.studentanalytics.model.Student;
import com.hcl.studentanalytics.report.PerformanceReport;
import com.hcl.studentanalytics.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {

    @Test
    void validatesStudentConstructorBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Student(0, "Bad ID", "CSE", 1, 80, 80, 80));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "  ", "CSE", 1, 80, 80, 80));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Name", "CSE", 9, 80, 80, 80));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Name", "CSE", 1, -1, 80, 80));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Name", "CSE", 1, 80, 101, 80));
    }

    @Test
    void filtersAbove75CalculatesAveragesAndFindsTopper() {
        StudentService service = new StudentService(StudentData.getStudents());
        assertTrue(service.getAllStudents().size() >= 10);

        List<Student> above75 = service.getStudentsAbovePercentage(75.0);
        assertEquals(8, above75.size());
        assertTrue(above75.stream().allMatch(s -> s.getPercentage() > 75.0));

        Student topper = service.findTopper().orElseThrow();
        assertEquals(107, topper.getStudentId());
        assertEquals(285.5, topper.getTotalMarks(), 0.01);

        assertEquals(service.calculateAveragePercentage(),
                service.calculateAverageTotalMarks() / 3.0, 0.01);
    }

    @Test
    void groupsByDepartmentSortsDescendingAndEnforcesImmutability() {
        StudentService service = new StudentService(StudentData.getStudents());
        Map<String, List<Student>> grouped = service.groupByDepartment();
        assertEquals(4, grouped.size());
        assertThrows(UnsupportedOperationException.class, () -> grouped.put("Bio", List.of()));
        assertThrows(UnsupportedOperationException.class, () -> grouped.get("Computer Science").clear());

        List<Student> sorted = service.getStudentsSortedByTotalMarksDesc();
        assertEquals(107, sorted.get(0).getStudentId());
        assertEquals(109, sorted.get(sorted.size() - 1).getStudentId());
    }

    @Test
    void handlesOptionalMissingStudentAndTiedToppers() {
        Student t1 = new Student(1, "Alice", "CS", 4, 90, 90, 90);
        Student t2 = new Student(2, "Bob", "IT", 4, 95, 85, 90);
        StudentService service = new StudentService(List.of(t1, t2));

        assertEquals(2, service.findAllToppers().size());
        assertTrue(service.findStudentById(1).isPresent());
        assertTrue(service.findStudentById(999).isEmpty());
    }

    @Test
    void asyncDepartmentReportCompletesCleanly() throws Exception {
        StudentService service = new StudentService(StudentData.getStudents());
        PerformanceReport report = new PerformanceReport(service);

        String text = report.generateDepartmentReportAsync().get(5, TimeUnit.SECONDS);
        assertTrue(text.contains("Department Name           : Computer Science"));
        assertTrue(text.contains("Department Name           : Artificial Intelligence"));
        assertTrue(text.contains("Performance Summary"));
    }
}
