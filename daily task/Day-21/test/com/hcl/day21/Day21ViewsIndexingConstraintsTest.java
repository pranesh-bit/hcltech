package com.hcl.day21;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day21ViewsIndexingConstraintsTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:day21_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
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
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
    }

    @Test
    void constraintsRejectBadDataViewsWorkExplainChangesAndCascadingDeletesBehaveCorrectly() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeAll(conn, parseStatements(Path.of("sql/schema_with_constraints.sql")));
            executeAll(conn, parseStatements(Path.of("sql/seed.sql")));

            // 1. Prove every constraint rejects bad data
            try (Statement st = conn.createStatement()) {
                // CHECK constraint: negative unit_price
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO products VALUES (999, 'Invalid Price', 1, 10, -10.00)"));
                // CHECK constraint: invalid order status
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO orders VALUES (9999, 1, '2026-04-01', 'UNKNOWN')"));
                // CHECK constraint: zero quantity
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO order_items VALUES (999, 1001, 101, 0, 0.00)"));
                // UNIQUE constraint: duplicate customer email
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO customers VALUES (99, 'Dup', 'aarav@shop.com', 'Chennai')"));
                // NOT NULL constraint: null customer_name
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO customers (customer_id, customer_name, email) VALUES (98, NULL, 'x@shop.com')"));
                // FOREIGN KEY constraint: non-existent customer_id
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO orders VALUES (9998, 999, '2026-04-01', 'PENDING')"));
            }

            // 2. Compare EXPLAIN before vs after composite index + verify views
            List<String> ops = parseStatements(Path.of("sql/constraints_views_indexes.sql"));
            String explainBefore = queryExplainPlan(conn, ops.get(0));
            assertTrue(explainBefore.contains("tableScan"), "Expected table scan before composite index");

            try (Statement st = conn.createStatement()) {
                st.execute(ops.get(1)); // CREATE INDEX idx_orders_customer_status_date
                st.execute(ops.get(2)); // CREATE UNIQUE INDEX uq_products_name
            }

            String explainAfter = queryExplainPlan(conn, ops.get(3));
            assertTrue(explainAfter.toLowerCase().contains("idx_orders_status_date"),
                    "Expected EXPLAIN plan to use composite index idx_orders_status_date, was: " + explainAfter);
            assertNotEquals(explainBefore, explainAfter);

            // Unique index rejects duplicate product_name
            try (Statement st = conn.createStatement()) {
                assertThrows(SQLException.class, () ->
                        st.execute("INSERT INTO products VALUES (998, '4K UltraSharp Monitor', 1, 10, 25000.00)"));
            }

            // Create and verify reporting views
            try (Statement st = conn.createStatement()) {
                st.execute(ops.get(4));
                st.execute(ops.get(5));
            }
            assertEquals(5, countRows(conn, ops.get(6)));
            assertEquals(4, countRows(conn, ops.get(7)));

            // 3. Test cascading deletes:
            // ON DELETE RESTRICT blocks deleting customer 1 who has orders
            try (Statement st = conn.createStatement()) {
                assertThrows(SQLException.class, () ->
                        st.execute("DELETE FROM customers WHERE customer_id = 1"));
            }
            // ON DELETE CASCADE deletes child order_items when order 1005 is deleted
            try (Statement st = conn.createStatement()) {
                st.execute("DELETE FROM orders WHERE order_id = 1005");
            }
            assertEquals(0, countRows(conn, "SELECT * FROM order_items WHERE order_id = 1005"));

            // ON DELETE SET NULL sets products.supplier_id to NULL when supplier 30 is deleted
            try (Statement st = conn.createStatement()) {
                st.execute("DELETE FROM suppliers WHERE supplier_id = 30");
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT supplier_id FROM products WHERE product_id = 105")) {
                assertTrue(rs.next());
                assertNull(rs.getObject(1));
            }
        }
    }

    private String queryExplainPlan(Connection conn, String sql) throws SQLException {
        StringBuilder sb = new StringBuilder();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                sb.append(rs.getString(1)).append('\n');
            }
        }
        return sb.toString();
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
