package com.hcl.assignment8.service;

import com.hcl.assignment8.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assignment8.dto.StudentDtos.StudentResponse;
import com.hcl.assignment8.dto.StudentDtos.UpdateMarksRequest;
import com.hcl.assignment8.exception.DuplicateStudentException;
import com.hcl.assignment8.exception.StudentNotFoundException;
import com.hcl.assignment8.model.StudentEntity;
import com.hcl.assignment8.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service handling student registration, grade calculation, lookup, updates, and deletion.
 */
@Service
public class StudentRecordService {

    private static final Logger log = LoggerFactory.getLogger(StudentRecordService.class);

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentRecordService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    @Transactional
    public StudentResponse registerStudent(CreateStudentRequest request) {
        String normalizedRoll = request.rollNumber().trim();
        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateStudentException("Student with roll number already exists: " + normalizedRoll);
        }

        String grade = gradeCalculator.calculateGrade(request.marks());
        StudentEntity entity = new StudentEntity(
                normalizedRoll,
                request.fullName().trim(),
                request.department().trim(),
                request.marks(),
                grade
        );
        StudentEntity saved = studentRepository.save(entity);
        log.info("Registered student roll={} with grade={}", saved.getRollNumber(), saved.getGrade());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        StudentEntity entity = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StudentResponse updateMarks(Long id, UpdateMarksRequest request) {
        StudentEntity entity = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        String updatedGrade = gradeCalculator.calculateGrade(request.marks());
        entity.setMarks(request.marks());
        entity.setGrade(updatedGrade);
        StudentEntity saved = studentRepository.save(entity);
        log.info("Updated marks for studentId={} to marks={} grade={}", id, saved.getMarks(), saved.getGrade());
        return toResponse(saved);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
        log.info("Deleted studentId={}", id);
    }

    private StudentResponse toResponse(StudentEntity entity) {
        return new StudentResponse(
                entity.getId(),
                entity.getRollNumber(),
                entity.getFullName(),
                entity.getDepartment(),
                entity.getMarks(),
                entity.getGrade(),
                gradeCalculator.isPassing(entity.getMarks())
        );
    }
}
