package com.hcl.day19;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day19CrudSqlTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:day19_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    }

    private void executeSqlScript(Connection conn, Path path) throws Exception {
        String raw = Files.readString(path);
        String cleaned = raw.replaceAll("(?m)^--.*$", "");
        for (String stmt : cleaned.split(";")) {
            String trimmed = stmt.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String upper = trimmed.toUpperCase();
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
                    st.execute(trimmed);
                }
            }
        }
    }

    @Test
    void schemaSeedAndAll12QueriesRunCleanlyFromScratch() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeSqlScript(conn, Path.of("sql/employees_departments_schema.sql"));
            executeSqlScript(conn, Path.of("sql/employees_departments_seed.sql"));

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM employees")) {
                assertTrue(rs.next());
                assertEquals(30, rs.getInt(1));
            }

            // Execute queries.sql including transactions and verify results
            executeSqlScript(conn, Path.of("sql/queries.sql"));

            // Verify Q2: names LIKE 'A%' -> 6 employees (Aarav, Ananya, Arjun, Aditi, Akash, Abhishek)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT full_name FROM employees WHERE full_name LIKE 'A%' ORDER BY full_name")) {
                List<String> names = new ArrayList<>();
                while (rs.next()) {
                    names.add(rs.getString(1));
                }
                assertEquals(6, names.size());
            }

            // Verify Q4: email IS NULL -> 3 employees (109, 116, 126)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM employees WHERE email IS NULL")) {
                assertTrue(rs.next());
                assertEquals(3, rs.getInt(1));
            }

            // Verify committed safe update on emp_id = 109 set bonus = 4000.00 and rolled-back delete kept 30 rows
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT bonus FROM employees WHERE emp_id = 109")) {
                assertTrue(rs.next());
                assertEquals(4000.00, rs.getDouble(1), 0.01);
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM employees")) {
                assertTrue(rs.next());
                assertEquals(30, rs.getInt(1));
            }
        }
    }
}
