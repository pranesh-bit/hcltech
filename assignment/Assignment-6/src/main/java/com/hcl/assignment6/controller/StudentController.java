package com.hcl.assignment6.controller;

import com.hcl.assignment6.dto.StudentDtos.*;
import com.hcl.assignment6.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Students", description = "CRUD REST APIs for managing student academic records")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List all students with pagination and optional department filter")
    @ApiResponse(responseCode = "200", description = "Students retrieved")
    public Page<StudentResponse> listStudents(
            @RequestParam(required = false) String department,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return studentService.listStudents(department, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student record by ID")
    @ApiResponse(responseCode = "200", description = "Student found")
    @ApiResponse(responseCode = "404", description = "Student not found")
    public StudentResponse getStudent(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PostMapping
    @Operation(summary = "Create a new student record")
    @ApiResponse(responseCode = "201", description = "Student created")
    @ApiResponse(responseCode = "400", description = "Bean validation error")
    @ApiResponse(responseCode = "409", description = "Duplicate roll number or email")
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = studentService.createStudent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace an existing student record (idempotent)")
    @ApiResponse(responseCode = "200", description = "Student updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @ApiResponse(responseCode = "409", description = "Duplicate roll number or email")
    public StudentResponse replaceStudent(
            @PathVariable Long id,
            @Valid @RequestBody CreateStudentRequest request
    ) {
        return studentService.updateStudent(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update fields of a student record")
    @ApiResponse(responseCode = "200", description = "Student patched")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @ApiResponse(responseCode = "409", description = "Duplicate email")
    public StudentResponse patchStudent(
            @PathVariable Long id,
            @Valid @RequestBody PatchStudentRequest request
    ) {
        return studentService.patchStudent(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student record by ID")
    @ApiResponse(responseCode = "204", description = "Student deleted")
    @ApiResponse(responseCode = "404", description = "Student not found")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
