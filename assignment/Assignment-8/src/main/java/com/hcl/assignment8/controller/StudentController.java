package com.hcl.assignment8.controller;

import com.hcl.assignment8.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assignment8.dto.StudentDtos.StudentResponse;
import com.hcl.assignment8.dto.StudentDtos.UpdateMarksRequest;
import com.hcl.assignment8.service.StudentRecordService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST controller exposing student management and grade calculation endpoints.
 */
@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentRecordService studentRecordService;

    public StudentController(StudentRecordService studentRecordService) {
        this.studentRecordService = studentRecordService;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> registerStudent(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = studentRecordService.registerStudent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<StudentResponse> listStudents() {
        return studentRecordService.listAllStudents();
    }

    @GetMapping("/{id}")
    public StudentResponse getStudent(@PathVariable Long id) {
        return studentRecordService.getStudentById(id);
    }

    @PatchMapping("/{id}/marks")
    public StudentResponse updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMarksRequest request
    ) {
        return studentRecordService.updateMarks(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentRecordService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
