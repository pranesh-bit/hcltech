/**
 * Represents a student's academic record with marks across three subjects.
 */
public class Student {

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double mark1;
    private final double mark2;
    private final double mark3;

    // Parameterized constructor initializing all student fields
    public Student(int studentId, String studentName, String department, int semester,
                   double mark1, double mark2, double mark3) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;
        this.mark1 = mark1;
        this.mark2 = mark2;
        this.mark3 = mark3;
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
