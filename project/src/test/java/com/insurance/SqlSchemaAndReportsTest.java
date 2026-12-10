package com.insurance;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies Day 19 (schema.sql, seed.sql, queries.sql) and Day 20 (reports.sql)
 * run cleanly from scratch in MySQL compatibility mode without duplicate-row inflation.
 */
class SqlSchemaAndReportsTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:project_sql_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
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

    private void executeScript(Connection conn, Path path) throws Exception {
        for (String sql : parseStatements(path)) {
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
    void projectSchemaSeedWith20PlusRowsAndAll5ReportsRunCleanly() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeScript(conn, Path.of("sql/schema.sql"));
            executeScript(conn, Path.of("sql/seed.sql"));

            String[] mainTables = {
                    "customers", "products", "quotes", "policies", "nominees",
                    "premium_installments", "claims", "claim_documents", "claim_stages", "settlements"
            };
            for (String table : mainTables) {
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    assertTrue(rs.next());
                    assertTrue(rs.getInt(1) >= 20, "Table " + table + " must have >= 20 rows");
                }
            }

            // Execute Day 19 CRUD queries + safe rolled-back transaction
            executeScript(conn, Path.of("sql/queries.sql"));

            // Execute Day 20: 5 business reports with JOIN + GROUP BY / HAVING
            List<String> reports = parseStatements(Path.of("sql/reports.sql"));
            assertEquals(5, reports.size());

            // Report 1: Claims ratio by product type (HEALTH, MOTOR, LIFE = 3 rows), no duplicate policy premium sum!
            double totalReportPremiums = 0.0;
            int categoryRows = 0;
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(reports.get(0))) {
                while (rs.next()) {
                    categoryRows++;
                    totalReportPremiums += rs.getDouble("total_premiums_collected");
                }
            }
            assertEquals(3, categoryRows);

            // Cross-check against direct SUM(premium_amount) on policies to prove zero join duplication
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT SUM(premium_amount) FROM policies")) {
                assertTrue(rs.next());
                assertEquals(rs.getDouble(1), totalReportPremiums, 0.01);
            }

            // Report 2: Quote-to-policy funnel
            assertTrue(countRows(conn, reports.get(1)) >= 10);

            // Report 3: Pending or Overdue installments (policies 1, 4, 8, 12 -> 4 rows)
            assertEquals(4, countRows(conn, reports.get(2)));

            // Report 4: Policies with zero claims (POL-LIF-1003, POL-LIF-1012 -> 2 rows)
            assertEquals(2, countRows(conn, reports.get(3)));

            // Report 5: Claims grouped by status (5 statuses)
            assertEquals(5, countRows(conn, reports.get(4)));

            // Module 5: Views, Indexes & Transactions
            executeScript(conn, Path.of("sql/constraints_views_indexes.sql"));
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM vw_active_policy_coverage")) {
                assertTrue(rs.next());
                assertEquals(17, rs.getInt(1));
            }

            executeScript(conn, Path.of("sql/transactions.sql"));
            // Scenario A settled CLM-2021 (60,000) and deducted from POL-HLT-1004 (820,000 -> 760,000)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT remaining_coverage FROM policies WHERE policy_number = 'POL-HLT-1004'")) {
                assertTrue(rs.next());
                assertEquals(760_000.00, rs.getDouble(1), 0.01);
            }
            // Scenario B rolled back deduction on POL-HLT-1001 -> stays 410,000.00
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT remaining_coverage FROM policies WHERE policy_number = 'POL-HLT-1001'")) {
                assertTrue(rs.next());
                assertEquals(410_000.00, rs.getDouble(1), 0.01);
            }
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
