/**
 * Represents a student's academic record with marks across three subjects.
 */
public class Student {

    private static final double MIN_MARK = 0.0;
    private static final double MAX_MARK = 100.0;

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double mark1;
    private final double mark2;
    private final double mark3;

    // Parameterized constructor initializing and validating all student fields
    public Student(int studentId, String studentName, String department, int semester,
                   double mark1, double mark2, double mark3) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive");
        }
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be blank");
        }
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be blank");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8");
        }
        validateMark(mark1, "Mark 1");
        validateMark(mark2, "Mark 2");
        validateMark(mark3, "Mark 3");

        this.studentId = studentId;
        this.studentName = studentName.trim();
        this.department = department.trim().toUpperCase();
        this.semester = semester;
        this.mark1 = mark1;
        this.mark2 = mark2;
        this.mark3 = mark3;
    }

    private static void validateMark(double mark, String label) {
        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new IllegalArgumentException(label + " must be between 0 and 100");
        }
    }

    // Getter methods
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

    public double getMark1() {
        return mark1;
    }

    public double getMark2() {
        return mark2;
    }

    public double getMark3() {
        return mark3;
    }

    // Calculates total marks obtained across all three subjects
    public double calculateTotalMarks() {
        return mark1 + mark2 + mark3;
    }

    // Calculates percentage out of 300 total marks
    public double calculatePercentage() {
        return calculateTotalMarks() / 3.0;
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Name: %-16s | Dept: %-4s | Sem: %d | Marks: [%.1f, %.1f, %.1f] | Total: %.1f | Percentage: %.2f%%",
                studentId, studentName, department, semester,
                mark1, mark2, mark3, calculateTotalMarks(), calculatePercentage()
        );
    }
}
