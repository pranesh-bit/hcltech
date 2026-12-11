package com.hcl.studentanalytics.data;

import com.hcl.studentanalytics.model.Student;

import java.util.List;

/**
 * Immutable seed dataset of 12 student records across 4 departments.
 */
public final class StudentData {

    private StudentData() {
    }

    public static List<Student> getStudents() {
        return List.of(
                new Student(101, "Aarav Sharma", "Computer Science", 5, 89.0, 92.0, 86.0),
                new Student(102, "Ananya Iyer", "Computer Science", 5, 78.0, 82.0, 80.0),
                new Student(103, "Arjun Mehta", "Computer Science", 3, 66.0, 70.0, 68.0),
                new Student(104, "Bhavya Nair", "Information Technology", 6, 94.0, 91.0, 89.0),
                new Student(105, "Chirag Patel", "Information Technology", 4, 70.0, 73.0, 69.0),
                new Student(106, "Divya Menon", "Information Technology", 6, 82.0, 79.5, 84.0),
                new Student(107, "Eshan Verma", "Artificial Intelligence", 5, 95.0, 94.0, 96.5),
                new Student(108, "Farah Khan", "Artificial Intelligence", 5, 84.5, 86.0, 82.5),
                new Student(109, "Gauri Deshmukh", "Artificial Intelligence", 3, 60.0, 63.0, 61.0),
                new Student(110, "Harsh Vardhan", "Electronics", 4, 79.0, 83.0, 77.5),
                new Student(111, "Ishita Bose", "Electronics", 6, 68.0, 72.0, 69.5),
                new Student(112, "Kabir Joshi", "Electronics", 4, 86.0, 88.5, 90.0)
        );
    }
}
