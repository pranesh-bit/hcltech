package com.assessment2.student.service;

import com.assessment2.student.exception.StudentNotFoundException;
import com.assessment2.student.model.PerformanceReportDtos.DepartmentPerformanceStats;
import com.assessment2.student.model.PerformanceReportDtos.PerformanceReport;
import com.assessment2.student.model.Student;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Service managing student academic records and generating analytics using
 * Modern Java (8-21) Lambdas, Functional Interfaces, Method References, Streams,
 * Collectors, Optional, Immutable Collections, and CompletableFuture.
 */
public class StudentPerformanceService {

    public static final double DISTINCTION_THRESHOLD_PERCENT = 75.0;

    public static final Predicate<Student> SCORED_ABOVE_75_PERCENT =
            student -> student.getPercentage() > DISTINCTION_THRESHOLD_PERCENT;

    public static final Comparator<Student> BY_TOTAL_MARKS_DESC =
            Comparator.comparingDouble(Student::getTotalMarks)
                    .reversed()
                    .thenComparing(Student::getStudentName);

    public static final Supplier<List<Student>> DEFAULT_STUDENTS_SUPPLIER = () -> List.of(
            new Student("STU-101", "Aarav Sharma", "CSE", 5, 92, 88, 95),
            new Student("STU-102", "Ananya Iyer", "CSE", 5, 78, 82, 80),
            new Student("STU-103", "Arjun Mehta", "ECE", 3, 68, 72, 70),
            new Student("STU-104", "Bhavya Nair", "IT", 7, 94, 91, 89),
            new Student("STU-105", "Chirag Patel", "MECH", 5, 62, 65, 58),
            new Student("STU-106", "Divya Menon", "ECE", 3, 85, 89, 84),
            new Student("STU-107", "Eshan Verma", "CSE", 7, 74, 76, 72),
            new Student("STU-108", "Farah Khan", "IT", 5, 81, 79, 86),
            new Student("STU-109", "Gauri Deshmukh", "MECH", 7, 77, 80, 75),
            new Student("STU-110", "Harsh Vardhan", "ECE", 5, 55, 60, 64),
            new Student("STU-111", "Ishita Bose", "IT", 3, 90, 93, 96),
            new Student("STU-112", "Kabir Joshi", "CSE", 3, 88, 84, 90)
    );

    private final Map<String, Student> studentStore = new LinkedHashMap<>();

    public void addStudent(Student student) {
        Objects.requireNonNull(student, "Student record cannot be null");
        if (studentStore.containsKey(student.getStudentId())) {
            throw new IllegalArgumentException("Duplicate student ID: " + student.getStudentId());
        }
        studentStore.put(student.getStudentId(), student);
    }

    public void addStudents(Collection<Student> students) {
        Objects.requireNonNull(students, "Students collection cannot be null");
        students.forEach(this::addStudent);
    }

    public List<Student> getAllStudents() {
        return List.copyOf(studentStore.values());
    }

    /**
     * Displays all student records using a decoupled {@link Consumer}.
     */
    public void displayAllStudents(Consumer<Student> printer) {
        Objects.requireNonNull(printer, "Printer consumer cannot be null");
        getAllStudents().forEach(printer);
    }

    /**
     * Filters students using a {@link Predicate} and Java Streams, returning an immutable list.
     */
    public List<Student> filterStudents(Predicate<Student> predicate) {
        Objects.requireNonNull(predicate, "Filter predicate cannot be null");
        return studentStore.values().stream()
                .filter(predicate)
                .toList();
    }

    public List<Student> findStudentsAbove75Percent() {
        return filterStudents(SCORED_ABOVE_75_PERCENT);
    }

    /**
     * Calculates overall average total marks using {@code mapToDouble()} and {@code average()}.
     */
    public double calculateAverageTotalMarks() {
        return studentStore.values().stream()
                .mapToDouble(Student::getTotalMarks)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates overall average percentage using {@code mapToDouble()} and {@code average()}.
     */
    public double calculateAveragePercentage() {
        return studentStore.values().stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);
    }

    /**
     * Identifies the student with the highest total marks wrapped in {@link Optional}.
     */
    public Optional<Student> findTopScoringStudent() {
        return studentStore.values().stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks));
    }

    /**
     * Groups students by department using {@code Collectors.groupingBy()} and returns an immutable map.
     */
    public Map<String, List<Student>> groupStudentsByDepartment() {
        Map<String, List<Student>> grouped = studentStore.values().stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        TreeMap::new,
                        Collectors.toUnmodifiableList()
                ));
        return Collections.unmodifiableMap(grouped);
    }

    /**
     * Sorts students descending by total marks using {@link Comparator}.
     */
    public List<Student> sortStudentsByTotalMarksDesc() {
        return studentStore.values().stream()
                .sorted(BY_TOTAL_MARKS_DESC)
                .toList();
    }

    /**
     * Looks up a student safely using {@link Optional}.
     */
    public Optional<Student> findStudentById(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(studentStore.get(studentId.strip().toUpperCase()));
    }

    public Student getStudentOrThrow(String studentId) {
        return findStudentById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student record unavailable for ID: " + studentId));
    }

    /**
     * Builds an immutable department-wise academic performance report.
     */
    public Map<String, DepartmentPerformanceStats> generateDepartmentWiseReport() {
        Map<String, List<Student>> byDept = groupStudentsByDepartment();
        Map<String, DepartmentPerformanceStats> report = new LinkedHashMap<>();

        for (Map.Entry<String, List<Student>> entry : byDept.entrySet()) {
            String dept = entry.getKey();
            List<Student> members = entry.getValue();

            double avgTotal = members.stream()
                    .mapToDouble(Student::getTotalMarks)
                    .average()
                    .orElse(0.0);
            double avgPercent = members.stream()
                    .mapToDouble(Student::getPercentage)
                    .average()
                    .orElse(0.0);
            long distinctionCount = members.stream()
                    .filter(SCORED_ABOVE_75_PERCENT)
                    .count();
            Student deptTopper = members.stream()
                    .max(Comparator.comparingDouble(Student::getTotalMarks))
                    .orElseThrow();

            report.put(dept, new DepartmentPerformanceStats(
                    dept,
                    members.size(),
                    avgTotal,
                    avgPercent,
                    distinctionCount,
                    deptTopper.getStudentName(),
                    deptTopper.getTotalMarks()
            ));
        }
        return Collections.unmodifiableMap(report);
    }

    /**
     * Generates the consolidated student performance report asynchronously via {@link CompletableFuture}.
     */
    public CompletableFuture<PerformanceReport> generatePerformanceReportAsync() {
        long startNs = System.nanoTime();
        List<Student> snapshot = getAllStudents();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        CompletableFuture<List<Student>> distinctionAndRankedFuture = CompletableFuture.supplyAsync(() -> {
            return snapshot.stream()
                    .sorted(BY_TOTAL_MARKS_DESC)
                    .toList();
        }, executor);

        CompletableFuture<Map<String, DepartmentPerformanceStats>> deptReportFuture = CompletableFuture.supplyAsync(
                this::generateDepartmentWiseReport, executor);

        return distinctionAndRankedFuture.thenCombine(deptReportFuture, (ranked, deptStats) -> {
                    List<Student> distinction = ranked.stream()
                            .filter(SCORED_ABOVE_75_PERCENT)
                            .toList();
                    double avgTotal = ranked.stream()
                            .mapToDouble(Student::getTotalMarks)
                            .average()
                            .orElse(0.0);
                    double avgPercent = ranked.stream()
                            .mapToDouble(Student::getPercentage)
                            .average()
                            .orElse(0.0);
                    Student topper = ranked.isEmpty() ? null : ranked.get(0);
                    long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
                    return new PerformanceReport(
                            ranked.size(),
                            avgTotal,
                            avgPercent,
                            topper,
                            distinction,
                            ranked,
                            deptStats,
                            elapsedMs
                    );
                })
                .whenComplete((result, ex) -> executor.shutdown());
    }
}
