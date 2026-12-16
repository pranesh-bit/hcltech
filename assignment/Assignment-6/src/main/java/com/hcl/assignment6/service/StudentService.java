package com.hcl.assignment6.service;

import com.hcl.assignment6.dto.StudentDtos.*;
import com.hcl.assignment6.entity.Student;
import com.hcl.assignment6.exception.DuplicateStudentException;
import com.hcl.assignment6.exception.StudentNotFoundException;
import com.hcl.assignment6.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> listStudents(String department, Pageable pageable) {
        Page<Student> page = (department == null || department.isBlank())
                ? studentRepository.findAll(pageable)
                : studentRepository.findByDepartmentIgnoreCase(department.strip(), pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findStudentOrThrow(id));
    }

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        String rollNumber = request.rollNumber().strip().toUpperCase();
        String email = request.email().strip().toLowerCase();

        if (studentRepository.existsByRollNumberIgnoreCase(rollNumber)) {
            throw new DuplicateStudentException("Roll number already registered: " + rollNumber);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateStudentException("Email already registered: " + email);
        }

        Student student = new Student(
                rollNumber,
                request.fullName().strip(),
                email,
                request.department().strip().toUpperCase(),
                request.semester(),
                request.cgpa()
        );
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateStudent(Long id, CreateStudentRequest request) {
        Student student = findStudentOrThrow(id);
        String rollNumber = request.rollNumber().strip().toUpperCase();
        String email = request.email().strip().toLowerCase();

        if (!student.getRollNumber().equalsIgnoreCase(rollNumber)
                && studentRepository.existsByRollNumberIgnoreCase(rollNumber)) {
            throw new DuplicateStudentException("Roll number already registered: " + rollNumber);
        }
        if (!student.getEmail().equalsIgnoreCase(email)
                && studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateStudentException("Email already registered: " + email);
        }

        student.setRollNumber(rollNumber);
        student.setFullName(request.fullName().strip());
        student.setEmail(email);
        student.setDepartment(request.department().strip().toUpperCase());
        student.setSemester(request.semester());
        student.setCgpa(request.cgpa());
        return toResponse(student);
    }

    @Transactional
    public StudentResponse patchStudent(Long id, PatchStudentRequest request) {
        Student student = findStudentOrThrow(id);

        if (request.fullName() != null && !request.fullName().isBlank()) {
            student.setFullName(request.fullName().strip());
        }
        if (request.email() != null && !request.email().isBlank()) {
            String email = request.email().strip().toLowerCase();
            if (!student.getEmail().equalsIgnoreCase(email)
                    && studentRepository.existsByEmailIgnoreCase(email)) {
                throw new DuplicateStudentException("Email already registered: " + email);
            }
            student.setEmail(email);
        }
        if (request.department() != null && !request.department().isBlank()) {
            student.setDepartment(request.department().strip().toUpperCase());
        }
        if (request.semester() != null) {
            student.setSemester(request.semester());
        }
        if (request.cgpa() != null) {
            student.setCgpa(request.cgpa());
        }
        if (request.active() != null) {
            student.setActive(request.active());
        }
        return toResponse(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        studentRepository.delete(student);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getRollNumber(),
                s.getFullName(),
                s.getEmail(),
                s.getDepartment(),
                s.getSemester(),
                s.getCgpa(),
                s.isActive(),
                s.getCreatedAt()
        );
    }
}
