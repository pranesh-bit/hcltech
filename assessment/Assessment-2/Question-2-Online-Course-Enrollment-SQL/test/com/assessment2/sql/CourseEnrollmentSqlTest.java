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
    void all8ModularSqlScriptsPassConstraintsViewsIndexesAndTransactions() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeAll(conn, parseStatements(Path.of("sql/create_tables.sql")));
            executeAll(conn, parseStatements(Path.of("sql/insert_data.sql")));

            // Verify minimum seed counts: >=10 students, >=5 courses, >=15 enrollments, >=15 payments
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
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO Enrollment VALUES (9999, 1, 101, '2026-02-01', 'ACTIVE')"));
            }

            // Task 3 & 4: basic_queries.sql
            List<String> basic = parseStatements(Path.of("sql/basic_queries.sql"));
            assertEquals(4, countRows(conn, basic.get(0))); // CSE students
            assertEquals(4, countRows(conn, basic.get(1))); // Fees BETWEEN 5000 AND 20000

            // Task 5 & 6: joins_and_subqueries.sql
            List<String> joins = parseStatements(Path.of("sql/joins_and_subqueries.sql"));
            assertEquals(6, countRows(conn, joins.get(0)));  // Multi-course students
            assertEquals(18, countRows(conn, joins.get(1))); // All students including 2 unenrolled

            // Task 7, 8 & 9: aggregations.sql
            List<String> aggs = parseStatements(Path.of("sql/aggregations.sql"));
            assertEquals(6, countRows(conn, aggs.get(0))); // Course-wise counts
            assertEquals(2, countRows(conn, aggs.get(1))); // Courses with > 3 enrollments (101, 102)
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(aggs.get(2))) {
                assertTrue(rs.next());
                assertEquals(160_500.00, rs.getDouble(1), 0.01);
            }

            // Task 10 & 11: views_and_indexes.sql (ROW_NUMBER view deduplicates retry attempts -> 16 rows)
            List<String> viewsIndexes = parseStatements(Path.of("sql/views_and_indexes.sql"));
            try (Statement st = conn.createStatement()) {
                st.execute(viewsIndexes.get(0));
            }
            assertEquals(16, countRows(conn, viewsIndexes.get(1)));
            try (Statement st = conn.createStatement()) {
                st.execute(viewsIndexes.get(2)); // CREATE INDEX
                st.execute(viewsIndexes.get(3)); // EXPLAIN
            }

            // Task 13: unpaid_enrollments.sql (1011 PENDING, 1014 FAILED, 1016 NOT_INITIATED -> 3 rows)
            List<String> unpaid = parseStatements(Path.of("sql/unpaid_enrollments.sql"));
            assertEquals(3, countRows(conn, unpaid.get(0)));

            // Task 12: transactions.sql (COMMIT payment 5017 + ROLLBACK fee update on course 101)
            executeAll(conn, parseStatements(Path.of("sql/transactions.sql")));

            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(aggs.get(2))) {
                assertTrue(rs.next());
                assertEquals(184_500.00, rs.getDouble(1), 0.01);
            }
            assertEquals(2, countRows(conn, unpaid.get(0)));
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT course_fee FROM Course WHERE course_id = 101")) {
                assertTrue(rs.next());
                assertEquals(15_000.00, rs.getDouble(1), 0.01);
            }
        }

        // Write real formatted query results to Query-Output.txt from a fresh execution
        writeObservedQueryOutput();
    }

    private void writeObservedQueryOutput() throws Exception {
        StringBuilder out = new StringBuilder();
        try (Connection conn = openMysqlCompatDb()) {
            executeAll(conn, parseStatements(Path.of("sql/create_tables.sql")));
            executeAll(conn, parseStatements(Path.of("sql/insert_data.sql")));

            appendQuery(conn, out, "Task 3: CSE Students (WHERE)", parseStatements(Path.of("sql/basic_queries.sql")).get(0));
            appendQuery(conn, out, "Task 4: Courses Fee 5,000 - 20,000 (BETWEEN)", parseStatements(Path.of("sql/basic_queries.sql")).get(1));
            appendQuery(conn, out, "Task 5: Students in Multiple Courses (INNER JOIN)", parseStatements(Path.of("sql/joins_and_subqueries.sql")).get(0));
            appendQuery(conn, out, "Task 6: All Students Including Unenrolled (LEFT JOIN)", parseStatements(Path.of("sql/joins_and_subqueries.sql")).get(1));
            appendQuery(conn, out, "Task 7: Course-Wise Enrollment Report (GROUP BY + COUNT)", parseStatements(Path.of("sql/aggregations.sql")).get(0));
            appendQuery(conn, out, "Task 8: Courses > 3 Enrollments (HAVING)", parseStatements(Path.of("sql/aggregations.sql")).get(1));
            appendQuery(conn, out, "Task 9: Total Successful Payment Revenue (SUM)", parseStatements(Path.of("sql/aggregations.sql")).get(2));

            List<String> viewsIndexes = parseStatements(Path.of("sql/views_and_indexes.sql"));
            try (Statement st = conn.createStatement()) {
                st.execute(viewsIndexes.get(0));
                st.execute(viewsIndexes.get(2));
            }
            appendQuery(conn, out, "Task 10: Student-Course-Payment View", viewsIndexes.get(1));
            appendQuery(conn, out, "Task 11: EXPLAIN Indexed Student Enrollment Query", viewsIndexes.get(3));
            appendQuery(conn, out, "Task 13: Enrolled Without Successful Payment", parseStatements(Path.of("sql/unpaid_enrollments.sql")).get(0));

            executeAll(conn, parseStatements(Path.of("sql/transactions.sql")));
            appendQuery(conn, out, "Task 12A: Committed Payment 5017", "SELECT payment_id, enrollment_id, amount, payment_status FROM Payment WHERE payment_id = 5017");
            appendQuery(conn, out, "Task 12B: Course 101 After ROLLBACK", "SELECT course_id, course_name, course_fee FROM Course WHERE course_id = 101");
        }
        Files.writeString(Path.of("Query-Output.txt"), out.toString());
    }

    private void appendQuery(Connection conn, StringBuilder out, String title, String sql) throws SQLException {
        out.append("=== ").append(title).append(" ===\n");
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            for (int c = 1; c <= cols; c++) {
                out.append(meta.getColumnLabel(c)).append(c < cols ? " | " : "\n");
            }
            while (rs.next()) {
                for (int c = 1; c <= cols; c++) {
                    out.append(String.valueOf(rs.getObject(c))).append(c < cols ? " | " : "\n");
                }
            }
        }
        out.append("\n");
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
