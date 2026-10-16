package assignment1;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Assignment 1 functional interface pipeline.
 */
class Assignment1Test {

    @Test
    void datasetShouldContainAtLeastTenStudents() {
        ArrayList<Student> students = StudentData.getSampleStudents();
        assertTrue(students.size() >= 10);
        assertEquals(12, students.size());
    }

    @Test
    void pipelineShouldFilterFormatAndConsumeOnlyPassedStudents() {
        ArrayList<Student> students = StudentData.getSampleStudents();
        StudentFilterService service = new StudentFilterService();

        List<String> output = new ArrayList<>();
        service.processPassedStudents(students, output::add);

        assertEquals(9, output.size());
        assertTrue(output.get(0).contains("ID: 101"));
        assertTrue(output.get(0).contains("Aarav Sharma"));
        assertTrue(output.get(0).contains("94"));
        assertTrue(output.stream().anyMatch(line -> line.contains("Siddharth Rao")));
        assertTrue(output.stream().noneMatch(line -> line.contains("Meera Joshi")));
        assertTrue(output.stream().noneMatch(line -> line.contains("Arjun Kulkarni")));
    }

    @Test
    void pipelineShouldHandleEmptyListSafely() {
        StudentFilterService service = new StudentFilterService();
        List<String> output = new ArrayList<>();

        service.processPassedStudents(List.of(), output::add);

        assertEquals(List.of("No student records available."), output);
    }
}
