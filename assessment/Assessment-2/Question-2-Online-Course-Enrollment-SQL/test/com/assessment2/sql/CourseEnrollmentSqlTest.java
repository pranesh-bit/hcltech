package com.assessment2.sql;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CourseEnrollmentSqlTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:assessment2_q2_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    }

    private List<String> parseStatements(Path path) throws Exception {
        String raw = Files.readString(path);
        String cleaned = raw.replaceAll("(?m)^--.*$", "");
        List<String> statements = new ArrayList<>();
        for (String stmt : cleaned.split(";")) {
            String trimmed = stmt.trim();
            if (!trimmed.isEmpty()) {
                statements.add(trimmed);
            }
        }
        return statements;
    }

    private void executeAll(Connection conn, List<String> statements) throws SQLException {
        for (String sql : statements) {
            String upper = sql.toUpperCase();
            try (Statement st = conn.createStatement()) {
                if (upper.equals("START TRANSACTION")) {
                    conn.setAutoCommit(false);
                } else if (upper.equals("COMMIT")) {
                    conn.commit();
                    conn.setAutoCommit(true);
                } else if (upper.equals("ROLLBACK")) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                } else {
                    st.execute(sql);
                }
            }
        }
    }

    @Test
    void allSqlTasksConstraintsViewsIndexesAndTransactionsWork() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeAll(conn, parseStatements(Path.of("sql/schema.sql")));
            executeAll(conn, parseStatements(Path.of("sql/seed.sql")));

            // Verify minimum seed counts: >=10 students, >=5 courses, >=15 enrollments
            assertTrue(queryScalarInt(conn, "SELECT COUNT(*) FROM Student") >= 10);
            assertTrue(queryScalarInt(conn, "SELECT COUNT(*) FROM Course") >= 5);
            assertTrue(queryScalarInt(conn, "SELECT COUNT(*) FROM Enrollment") >= 15);
            assertTrue(queryScalarInt(conn, "SELECT COUNT(*) FROM Payment") >= 15);

            // Verify CHECK & UNIQUE constraints reject invalid inserts
            try (Statement st = conn.createStatement()) {
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO Course VALUES (999, 'Bad Fee', 'Test', -500.00)"));
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO Student VALUES (999, 'Dup Email', 'CSE', 'aarav.sharma@college.edu', '2026-01-01')"));
            }

            List<String> queryStatements = parseStatements(Path.of("sql/queries.sql"));

            // Task 3: CSE students -> 4 (Aarav, Ananya, Eshan, Ishita)
            assertEquals(4, countRows(conn, queryStatements.get(0)));

            // Task 4: Courses BETWEEN 5000 AND 20000 -> 4 courses (101, 102, 105, 106)
            assertEquals(4, countRows(conn, queryStatements.get(1)));

            // Task 5: Students in multiple courses -> 5 students (1, 2, 4, 7, 8, 10 -> 6 students)
            assertEquals(6, countRows(conn, queryStatements.get(2)));

            // Task 6: LEFT JOIN all students (16 enrolled rows + 2 unenrolled students = 18 rows)
            assertEquals(18, countRows(conn, queryStatements.get(3)));

            // Task 7: Course-wise enrollment report -> 6 courses
            assertEquals(6, countRows(conn, queryStatements.get(4)));

            // Task 8: Courses with > 3 enrollments -> 2 courses (101=5, 102=4)
            assertEquals(2, countRows(conn, queryStatements.get(5)));

            // Task 9: Total revenue from SUCCESS payments -> 160500.00
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(queryStatements.get(6))) {
                assertTrue(rs.next());
                assertEquals(160_500.00, rs.getDouble(1), 0.01);
            }

            // Task 10: Create VIEW and verify 16 rows
            try (Statement st = conn.createStatement()) {
                st.execute(queryStatements.get(7));
            }
            assertEquals(16, countRows(conn, "SELECT * FROM vw_student_course_payment_summary"));

            // Task 13: Enrolled but not completed payment -> 3 rows (1011 PENDING, 1014 FAILED, 1016 NULL)
            assertEquals(3, countRows(conn, queryStatements.get(8)));

            // Task 12: Execute COMMIT and ROLLBACK transaction blocks
            executeAll(conn, queryStatements.subList(9, queryStatements.size()));

            // After COMMIT of payment 5016 (24000.00), revenue = 184500.00 and incomplete payments = 2
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(queryStatements.get(6))) {
                assertTrue(rs.next());
                assertEquals(184_500.00, rs.getDouble(1), 0.01);
            }
            assertEquals(2, countRows(conn, queryStatements.get(8)));

            // After ROLLBACK on Course 101, fee remains 15000.00
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT course_fee FROM Course WHERE course_id = 101")) {
                assertTrue(rs.next());
                assertEquals(15_000.00, rs.getDouble(1), 0.01);
            }
        }
    }

    private int queryScalarInt(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }

    private int countRows(Connection conn, String sql) throws SQLException {
        int count = 0;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                count++;
            }
        }
        return count;
    }
}
