package assignment5;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Assignment5SqlTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:assignment5_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    }

    private List<String> parseStatements(Path path) throws Exception {
        String raw = Files.readString(path).replaceAll("(?m)^--.*$", "");
        List<String> statements = new ArrayList<>();
        for (String stmt : raw.split(";")) {
            String trimmed = stmt.trim();
            if (!trimmed.isEmpty()) statements.add(trimmed);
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
    void allAssignment5SqlTasksVerifyCleanlyAndGenerateSampleOutput() throws Exception {
        StringBuilder output = new StringBuilder();
        try (Connection conn = openMysqlCompatDb()) {
            executeAll(conn, parseStatements(Path.of("sql/01_schema.sql")));
            executeAll(conn, parseStatements(Path.of("sql/02_seed.sql")));

            // Verify seed counts (>= 10 students, >= 5 courses)
            assertEquals(12, queryScalarInt(conn, "SELECT COUNT(*) FROM Student"));
            assertEquals(6, queryScalarInt(conn, "SELECT COUNT(*) FROM Course"));
            assertEquals(16, queryScalarInt(conn, "SELECT COUNT(*) FROM Enrollment"));

            List<String> queries = parseStatements(Path.of("sql/03_queries_joins_transactions.sql"));

            // Task 3A (WHERE): Computer Science students = 4
            assertEquals(4, recordQuery(conn, output, "Task 3A: WHERE (Computer Science)", queries.get(0)));
            // Task 3B (IN): CS + IT = 7
            assertEquals(7, recordQuery(conn, output, "Task 3B: IN (CS & IT)", queries.get(1)));
            // Task 3C (BETWEEN): Fee 5,000 to 18,000 = 4 courses
            assertEquals(4, recordQuery(conn, output, "Task 3C: BETWEEN (Fee 5,000 - 18,000)", queries.get(2)));
            // Task 3D (LIKE): Names starting with 'A' = 3 (Aarav, Ananya, Arjun)
            assertEquals(3, recordQuery(conn, output, "Task 3D: LIKE 'A%'", queries.get(3)));

            // Task 4A (INNER JOIN): 16 enrolled rows
            assertEquals(16, recordQuery(conn, output, "Task 4A: INNER JOIN (Enrolled Students)", queries.get(4)));
            // Task 4B (LEFT JOIN): 16 enrolled rows + 2 unenrolled students = 18 rows
            assertEquals(18, recordQuery(conn, output, "Task 4B: LEFT JOIN (All Students)", queries.get(5)));

            // Task 5 (GROUP BY, HAVING, COUNT, AVG): 5 courses with >= 2 enrollments
            assertEquals(5, recordQuery(conn, output, "Task 5: Course-Wise Report (GROUP BY + HAVING + COUNT + AVG)", queries.get(6)));

            // Task 6 (COMMIT & ROLLBACK)
            executeAll(conn, queries.subList(7, queries.size()));
            assertEquals(17, queryScalarInt(conn, "SELECT COUNT(*) FROM Enrollment"));
            assertEquals(1, recordQuery(conn, output, "Task 6A: Committed Enrollment 1017",
                    "SELECT enrollment_id, student_id, course_id, status FROM Enrollment WHERE enrollment_id = 1017"));
            assertEquals(1, recordQuery(conn, output, "Task 6B: Course 101 Fee After ROLLBACK",
                    "SELECT course_id, course_name, course_fee FROM Course WHERE course_id = 101"));
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT course_fee FROM Course WHERE course_id = 101")) {
                assertTrue(rs.next());
                assertEquals(15000.00, rs.getDouble(1), 0.01);
            }
        }
        Files.writeString(Path.of("sample-output.txt"), output.toString());
    }

    private int queryScalarInt(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }

    private int recordQuery(Connection conn, StringBuilder out, String title, String sql) throws SQLException {
        int rows = 0;
        out.append("=== ").append(title).append(" ===\n");
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            for (int c = 1; c <= cols; c++) {
                out.append(meta.getColumnLabel(c)).append(c < cols ? " | " : "\n");
            }
            while (rs.next()) {
                rows++;
                for (int c = 1; c <= cols; c++) {
                    out.append(String.valueOf(rs.getObject(c))).append(c < cols ? " | " : "\n");
                }
            }
        }
        out.append("\n");
        return rows;
    }
}
