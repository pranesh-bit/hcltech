package assignment3;

/**
 * Console entry point for the Assignment 3 Student Record Application.
 */
public class Assignment3App {

    public static void main(String[] args) {
        StudentRecordService service = new StudentRecordService();
        for (Student student : StudentData.createSampleStudents()) {
            service.addStudent(student);
        }

        System.out.println("=== Assignment 3: Student Record Application ===");
        System.out.println("Total Students Registered: " + service.getAllStudents().size());

        System.out.println("\nAll Student Records & Academic Standing:");
        for (Student student : service.getAllStudents()) {
            System.out.printf("ID: %d | Name: %-14s | Dept: %-3s | Marks: %3d | Standing: %s%n",
                    student.getId(),
                    student.getName(),
                    student.getDepartment(),
                    student.getMarks(),
                    service.evaluateStanding(student));
        }

        System.out.println("\nFeature Branch Demo — Lookup ID 102:");
        service.findById(102).ifPresentOrElse(
                s -> System.out.println("Found: " + s),
                () -> System.out.println("Student not found.")
        );

        System.out.println("\nFeature Branch Demo — CSE Department Filter:");
        service.findByDepartment("CSE").forEach(System.out::println);

        System.out.println("\nFeature Branch Demo — Update Marks for ID 106 (64 -> 72):");
        Student updated = service.updateMarks(106, 72);
        System.out.println("Updated: " + updated + " | New Standing: " + service.evaluateStanding(updated));
    }
}
