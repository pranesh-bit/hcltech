package assignment3;

/**
 * Immutable Student record entity with validation.
 */
public class Student {

    private final int id;
    private final String name;
    private final String department;
    private final int marks;

    /**
     * Creates a validated Student instance.
     *
     * @param id         positive unique student ID
     * @param name       non-blank student name
     * @param department non-blank department code
     * @param marks      score between 0 and 100 inclusive
     */
    public Student(int id, String name, String department, int marks) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department must not be blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
        this.id = id;
        this.name = name.trim();
        this.department = department.trim();
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getMarks() {
        return marks;
    }

    public Student withMarks(int newMarks) {
        return new Student(this.id, this.name, this.department, newMarks);
    }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', department='%s', marks=%d}",
                id, name, department, marks);
    }
}
