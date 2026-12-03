package assignment3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Assignment3Test {

    private StudentRecordService service;

    @BeforeEach
    void setUp() {
        service = new StudentRecordService();
        for (Student student : StudentData.createSampleStudents()) {
            service.addStudent(student);
        }
    }

    @Test
    void rejectsDuplicateStudentId() {
        Student duplicate = new Student(101, "Another Student", "CSE", 75);
        assertThrows(IllegalArgumentException.class, () -> service.addStudent(duplicate));
    }

    @Test
    void findsStudentByIdAndDepartment() {
        assertTrue(service.findById(102).isPresent());
        assertEquals("Diya Nair", service.findById(102).orElseThrow().getName());
        assertTrue(service.findById(999).isEmpty());

        List<Student> cseStudents = service.findByDepartment("cse");
        assertEquals(2, cseStudents.size());
    }

    @Test
    void updatesMarksWithoutMutatingOriginalInstance() {
        Student updated = service.updateMarks(106, 72);
        assertEquals(72, updated.getMarks());
        assertEquals(72, service.findById(106).orElseThrow().getMarks());
        assertEquals("MERIT", service.evaluateStanding(updated));
    }

    @Test
    void evaluatesCombinedStandingFromResolvedConflictRule() {
        assertEquals("DISTINCTION", service.evaluateStanding(new Student(201, "A", "CSE", 85)));
        assertEquals("MERIT", service.evaluateStanding(new Student(202, "B", "CSE", 65)));
        assertEquals("PASS", service.evaluateStanding(new Student(203, "C", "CSE", 50)));
        assertEquals("FAIL", service.evaluateStanding(new Student(204, "D", "CSE", 49)));
    }
}
