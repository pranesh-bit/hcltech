package com.hcl.day20;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day20JoinsAggregationsTest {

    private Connection openMysqlCompatDb() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:day20_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    }

    private List<String> parseStatements(Path path) throws Exception {
        String raw = Files.readString(path);
        String cleaned = raw.replaceAll("(?m)--.*$", "");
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
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
    }

    @Test
    void all10JoinsAndAggregationsReturnExpectedCounts() throws Exception {
        try (Connection conn = openMysqlCompatDb()) {
            executeScript(conn, Path.of("sql/ecommerce_schema.sql"));
            executeScript(conn, Path.of("sql/ecommerce_seed.sql"));

            List<String> queries = parseStatements(Path.of("sql/joins.sql"));
            assertEquals(10, queries.size());

            // Q1: Customers with no orders -> Eshan Verma, Farah Khan (2 rows)
            assertEquals(2, countRows(conn, queries.get(0)));

            // Q2: Revenue per category (COMPLETED) -> Electronics, Furniture, Accessories (3 rows)
            assertEquals(3, countRows(conn, queries.get(1)));

            // Q3: Categories with AVG(line_total) > 15,000 -> Furniture (21250), Electronics (20000) (2 rows)
            assertEquals(2, countRows(conn, queries.get(2)));

            // Q4: Employee-manager self join -> 6 employees
            assertEquals(6, countRows(conn, queries.get(3)));

            // Q5: FULL OUTER emulated with UNION -> 8 products + 1 unmatched supplier = 9 rows
            assertEquals(9, countRows(conn, queries.get(4)));

            // Q6: COUNT(*) vs COUNT(manager_id) -> 6 total, 5 with manager, 1 executive
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(queries.get(5))) {
                assertTrue(rs.next());
                assertEquals(6, rs.getInt(1));
                assertEquals(5, rs.getInt(2));
                assertEquals(1, rs.getInt(3));
            }

            // Q7: Big spenders >= 30,000 -> Aarav (57500), Bhavya (36000) (2 rows)
            assertEquals(2, countRows(conn, queries.get(6)));

            // Q8: Never ordered products -> Webcam 1080p HD (1 row)
            assertEquals(1, countRows(conn, queries.get(7)));

            // Q9: RIGHT JOIN suppliers -> 4 suppliers
            assertEquals(4, countRows(conn, queries.get(8)));

            // Q10: Per-customer summary with no duplicate inflation -> 6 customers
            assertEquals(6, countRows(conn, queries.get(9)));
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
