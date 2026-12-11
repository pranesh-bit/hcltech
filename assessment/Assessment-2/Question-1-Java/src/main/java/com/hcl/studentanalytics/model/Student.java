package com.hcl.studentanalytics.model;

import java.util.Objects;

/**
 * Immutable domain model representing a student's academic record across three subjects.
 */
public class Student {

    private static final double MIN_MARK = 0.0;
    private static final double MAX_MARK = 100.0;
    private static final int SUBJECT_COUNT = 3;

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double subject1Marks;
    private final double subject2Marks;
    private final double subject3Marks;

    public Student(
            int studentId,
            String studentName,
            String department,
            int semester,
            double subject1Marks,
            double subject2Marks,
            double subject3Marks
    ) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department must not be blank.");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8.");
        }

        this.studentId = studentId;
        this.studentName = studentName.strip();
        this.department = department.strip();
        this.semester = semester;
        this.subject1Marks = validateMarks(subject1Marks, "Subject 1");
        this.subject2Marks = validateMarks(subject2Marks, "Subject 2");
        this.subject3Marks = validateMarks(subject3Marks, "Subject 3");
    }

    private static double validateMarks(double marks, String label) {
        if (Double.isNaN(marks) || marks < MIN_MARK || marks > MAX_MARK) {
            throw new IllegalArgumentException(label + " marks must be between 0 and 100, got: " + marks);
        }
        return marks;
    }

    public int getStudentId() {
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

    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double getPercentage() {
        return getTotalMarks() / SUBJECT_COUNT;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return studentId == student.studentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Name: %-16s | Dept: %-23s | Sem: %d | Marks: [%.1f, %.1f, %.1f] | Total: %.1f/300 | Percentage: %.2f%%",
                studentId,
                studentName,
                department,
                semester,
                subject1Marks,
                subject2Marks,
                subject3Marks,
                getTotalMarks(),
                getPercentage()
        );
    }
}
