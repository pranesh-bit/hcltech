package assignment3;

import java.util.List;

/**
 * Sample student dataset for Assignment 3.
 */
public final class StudentData {

    private StudentData() {
    }

    public static List<Student> createSampleStudents() {
        return List.of(
                new Student(101, "Aarav Sharma", "CSE", 92),
                new Student(102, "Diya Nair", "ECE", 76),
                new Student(103, "Rohan Verma", "CSE", 58),
                new Student(104, "Sneha Iyer", "IT", 42),
                new Student(105, "Karthik Reddy", "ECE", 88),
                new Student(106, "Meera Joshi", "IT", 64)
        );
    }
}
