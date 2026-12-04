package assignment3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages Student records in memory with lookup, marks update, and standing evaluation.
 */
public class StudentRecordService {

    private final Map<Integer, Student> records = new LinkedHashMap<>();

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        if (records.containsKey(student.getId())) {
            throw new IllegalArgumentException("Duplicate student ID: " + student.getId());
        }
        records.put(student.getId(), student);
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(records.get(id));
    }

    public List<Student> findByDepartment(String department) {
        if (department == null || department.isBlank()) {
            return List.of();
        }
        String target = department.trim();
        return records.values().stream()
                .filter(s -> s.getDepartment().equalsIgnoreCase(target))
                .toList();
    }

    public Student updateMarks(int id, int newMarks) {
        Student existing = records.get(id);
        if (existing == null) {
            throw new IllegalArgumentException("Student not found with ID: " + id);
        }
        Student updated = existing.withMarks(newMarks);
        records.put(id, updated);
        return updated;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(new ArrayList<>(records.values()));
    }

    public String evaluateStanding(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        // Combined standing rule: honors tiers + pass/fail threshold
        if (student.getMarks() >= 85) {
            return "DISTINCTION";
        }
        if (student.getMarks() >= 65) {
            return "MERIT";
        }
        return student.getMarks() >= 50 ? "PASS" : "FAIL";
    }
}
