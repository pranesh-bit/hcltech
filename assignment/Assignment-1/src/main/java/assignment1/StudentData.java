package assignment1;

import java.util.ArrayList;

/**
 * Supplies sample Student records stored in an ArrayList.
 */
public final class StudentData {

    private StudentData() {
        // Utility class; prevent instantiation.
    }

    /**
     * Returns an ArrayList containing 12 students with both passed (>= 50)
     * and failed (< 50) marks.
     *
     * @return ArrayList of sample Student objects
     */
    public static ArrayList<Student> getSampleStudents() {
        ArrayList<Student> students = new ArrayList<>();
        students.add(new Student(101, "Aarav Sharma", 94));
        students.add(new Student(102, "Diya Nair", 86));
        students.add(new Student(103, "Rohan Verma", 73));
        students.add(new Student(104, "Sneha Iyer", 64));
        students.add(new Student(105, "Karthik Reddy", 55));
        students.add(new Student(106, "Meera Joshi", 42));
        students.add(new Student(107, "Vikram Patel", 91));
        students.add(new Student(108, "Ananya Das", 35));
        students.add(new Student(109, "Siddharth Rao", 50));
        students.add(new Student(110, "Pooja Menon", 78));
        students.add(new Student(111, "Arjun Kulkarni", 49));
        students.add(new Student(112, "Neha Gupta", 82));
        return students;
    }
}
