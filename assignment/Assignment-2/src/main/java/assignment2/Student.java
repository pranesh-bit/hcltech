package assignment2;

/**
 * Represents a student with an ID, name, and marks (0-100).
 */
public class Student {

    private final int id;
    private final String name;
    private final int marks;

    /**
     * Creates a validated Student instance.
     *
     * @param id    positive unique student ID
     * @param name  non-blank student name
     * @param marks score between 0 and 100 inclusive
     */
    public Student(int id, String name, int marks) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
        this.id = id;
        this.name = name.trim();
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMarks() {
        return marks;
    }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', marks=%d}", id, name, marks);
    }
}
