package com.assessment2.student.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable domain model representing a student and marks across three subjects.
 */
public class Student {

    private final String studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double subject1Marks;
    private final double subject2Marks;
    private final double subject3Marks;

    public Student(
            String studentId,
            String studentName,
            String department,
            int semester,
            double subject1Marks,
            double subject2Marks,
            double subject3Marks
    ) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be blank");
        }
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be blank");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8");
        }
        validateMarks(subject1Marks, "Subject 1");
        validateMarks(subject2Marks, "Subject 2");
        validateMarks(subject3Marks, "Subject 3");

        this.studentId = studentId.strip().toUpperCase();
        this.studentName = studentName.strip();
        this.department = department.strip().toUpperCase();
        this.semester = semester;
        this.subject1Marks = subject1Marks;
        this.subject2Marks = subject2Marks;
        this.subject3Marks = subject3Marks;
    }

    private static void validateMarks(double marks, String subjectLabel) {
        if (marks < 0.0 || marks > 100.0) {
            throw new IllegalArgumentException(subjectLabel + " marks must be between 0 and 100");
        }
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getSubject1Marks() {
        return subject1Marks;
    }

    public double getSubject2Marks() {
        return subject2Marks;
    }

    public double getSubject3Marks() {
        return subject3Marks;
    }

    public List<Double> getAllSubjectMarks() {
        return List.of(subject1Marks, subject2Marks, subject3Marks);
    }

    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-18s | %-5s | Sem %d | Marks: [%5.1f, %5.1f, %5.1f] | Total: %6.2f | %6.2f%%",
                studentId, studentName, department, semester,
                subject1Marks, subject2Marks, subject3Marks, getTotalMarks(), getPercentage());
    }
}
