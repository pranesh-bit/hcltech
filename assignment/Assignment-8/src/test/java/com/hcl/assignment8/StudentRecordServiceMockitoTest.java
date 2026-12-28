package com.hcl.assignment8;

import com.hcl.assignment8.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assignment8.dto.StudentDtos.StudentResponse;
import com.hcl.assignment8.dto.StudentDtos.UpdateMarksRequest;
import com.hcl.assignment8.exception.DuplicateStudentException;
import com.hcl.assignment8.exception.StudentNotFoundException;
import com.hcl.assignment8.model.StudentEntity;
import com.hcl.assignment8.repository.StudentRepository;
import com.hcl.assignment8.service.GradeCalculator;
import com.hcl.assignment8.service.StudentRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentRecordService Mockito Behavior Verification Tests")
class StudentRecordServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    @Captor
    private ArgumentCaptor<StudentEntity> studentCaptor;

    private StudentRecordService studentRecordService;

    @BeforeEach
    void setUp() {
        studentRecordService = new StudentRecordService(studentRepository, new GradeCalculator());
    }

    @Test
    @DisplayName("registerStudent calculates grade, trims fields, and saves entity via repository")
    void shouldRegisterStudentAndPersistCalculatedGrade() {
        CreateStudentRequest request = new CreateStudentRequest(" CS101 ", " Aarav Kumar ", " CSE ", 75);
        when(studentRepository.existsByRollNumberIgnoreCase("CS101")).thenReturn(false);
        when(studentRepository.save(any(StudentEntity.class))).thenAnswer(invocation -> {
            StudentEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        StudentResponse response = studentRecordService.registerStudent(request);

        verify(studentRepository).existsByRollNumberIgnoreCase("CS101");
        verify(studentRepository).save(studentCaptor.capture());
        verifyNoMoreInteractions(studentRepository);

        StudentEntity persisted = studentCaptor.getValue();
        assertAll(
                () -> assertEquals("CS101", persisted.getRollNumber()),
                () -> assertEquals("Aarav Kumar", persisted.getFullName()),
                () -> assertEquals("CSE", persisted.getDepartment()),
                () -> assertEquals(75, persisted.getMarks()),
                () -> assertEquals("DISTINCTION", persisted.getGrade()),
                () -> assertEquals(1L, response.id()),
                () -> assertEquals("DISTINCTION", response.grade()),
                () -> assertTrue(response.passed())
        );
    }

    @Test
    @DisplayName("registerStudent throws DuplicateStudentException and never calls save when roll exists")
    void shouldRejectDuplicateRollNumberWithoutSaving() {
        CreateStudentRequest request = new CreateStudentRequest("CS101", "Aarav Kumar", "CSE", 80);
        when(studentRepository.existsByRollNumberIgnoreCase("CS101")).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> studentRecordService.registerStudent(request));

        verify(studentRepository).existsByRollNumberIgnoreCase("CS101");
        verify(studentRepository, never()).save(any(StudentEntity.class));
    }

    @Test
    @DisplayName("getStudentById returns mapped response when found and throws when missing")
    void shouldHandleStudentLookupFoundAndMissing() {
        StudentEntity existing = new StudentEntity("EC202", "Priya Nair", "ECE", 49, "FAIL");
        existing.setId(42L);
        when(studentRepository.findById(42L)).thenReturn(Optional.of(existing));
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        StudentResponse found = studentRecordService.getStudentById(42L);

        assertAll(
                () -> assertEquals(42L, found.id()),
                () -> assertEquals("FAIL", found.grade()),
                () -> assertFalse(found.passed())
        );
        assertThrows(StudentNotFoundException.class, () -> studentRecordService.getStudentById(999L));
    }

    @Test
    @DisplayName("updateMarks recalculates grade boundary from 49 (FAIL) to 50 (PASS)")
    void shouldRecalculateGradeOnUpdateMarks() {
        StudentEntity existing = new StudentEntity("ME301", "Vikram Singh", "MECH", 49, "FAIL");
        existing.setId(7L);
        when(studentRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(StudentEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse updated = studentRecordService.updateMarks(7L, new UpdateMarksRequest(50));

        verify(studentRepository).save(studentCaptor.capture());
        assertAll(
                () -> assertEquals(50, studentCaptor.getValue().getMarks()),
                () -> assertEquals("PASS", studentCaptor.getValue().getGrade()),
                () -> assertEquals("PASS", updated.grade()),
                () -> assertTrue(updated.passed())
        );
    }

    @Test
    @DisplayName("listAllStudents maps entities returned from repository")
    void shouldListAllStudents() {
        StudentEntity s1 = new StudentEntity("CS101", "Aarav", "CSE", 100, "DISTINCTION");
        s1.setId(1L);
        StudentEntity s2 = new StudentEntity("CS102", "Diya", "CSE", 49, "FAIL");
        s2.setId(2L);
        when(studentRepository.findAll()).thenReturn(List.of(s1, s2));

        List<StudentResponse> responses = studentRecordService.listAllStudents();

        assertAll(
                () -> assertEquals(2, responses.size()),
                () -> assertTrue(responses.get(0).passed()),
                () -> assertFalse(responses.get(1).passed())
        );
        verify(studentRepository).findAll();
    }

    @Test
    @DisplayName("deleteStudent deletes existing student and skips deleteById when absent")
    void shouldDeleteExistingStudentOrThrowWhenMissing() {
        when(studentRepository.existsById(5L)).thenReturn(true);
        when(studentRepository.existsById(6L)).thenReturn(false);

        studentRecordService.deleteStudent(5L);
        verify(studentRepository).deleteById(5L);

        assertThrows(StudentNotFoundException.class, () -> studentRecordService.deleteStudent(6L));
        verify(studentRepository).existsById(5L);
        verify(studentRepository).existsById(6L);
        verify(studentRepository, never()).deleteById(6L);
    }
}
