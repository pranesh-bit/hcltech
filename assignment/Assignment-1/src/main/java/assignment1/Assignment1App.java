package assignment1;

import java.util.ArrayList;

/**
 * Entry point for Assignment 1: Functional Interfaces and Collections.
 */
public class Assignment1App {

    public static void main(String[] args) {
        ArrayList<Student> students = StudentData.getSampleStudents();
        StudentFilterService service = new StudentFilterService();

        System.out.println("=== Assignment 1: Functional Interfaces & Collections ===");
        System.out.println("Total students in ArrayList: " + students.size());
        System.out.println();
        System.out.println("All Students:");
        students.forEach(System.out::println);

        System.out.println();
        System.out.println("Passed Students (marks >= 50 via Predicate -> Function -> Consumer):");
        service.printPassedStudents(students);
    }
}
