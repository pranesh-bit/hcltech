package com.hcl.day23;

import com.hcl.day23.AiStreamValidationLab.OrderLine;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class Day23AiValidationTest {

    @Test
    void all3CorrectedStreamPipelinesMatchKnownAnswers() {
        List<OrderLine> dataset = AiStreamValidationLab.sampleDataset();

        Map<String, Double> revenue = AiStreamValidationLab.paidRevenueByCategory(dataset);
        assertEquals(2, revenue.size());
        assertEquals(25000.0, revenue.get("Electronics"), 0.01);
        assertEquals(18000.0, revenue.get("Furniture"), 0.01);

        Map<String, Double> customerSpend = AiStreamValidationLab.totalSpendByCustomer(dataset);
        assertEquals(20000.0, customerSpend.get("Alice"), 0.01);
        assertEquals(23000.0, customerSpend.get("Bob"), 0.01);
        assertEquals(1500.0, customerSpend.get("Charlie"), 0.01);

        Map<Boolean, List<String>> partitioned = AiStreamValidationLab.partitionOrderIdsByPayment(dataset);
        assertEquals(List.of("ORD-1", "ORD-2", "ORD-3", "ORD-5"), partitioned.get(true));
        assertEquals(List.of("ORD-4"), partitioned.get(false));
    }

    @Test
    void all3CorrectedAiSqlReportsMatchKnownAnswers() throws Exception {
        String raw = Files.readString(Path.of("sql/ai_sql_validation.sql")).replaceAll("(?m)^--.*$", "");
        List<String> statements = new ArrayList<>();
        for (String stmt : raw.split(";")) {
            String trimmed = stmt.trim();
            if (!trimmed.isEmpty()) statements.add(trimmed);
        }

        try (Connection conn = DriverManager.getConnection(
                "jdbc:h2:mem:day23_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE")) {
            // Setup DDL + Seed (first 6 statements)
            for (int i = 0; i < 6; i++) {
                try (Statement st = conn.createStatement()) {
                    st.execute(statements.get(i));
                }
            }

            // Report 1: 3 customers including Charlie=0
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(statements.get(6))) {
                List<Integer> counts = new ArrayList<>();
                while (rs.next()) counts.add(rs.getInt("order_count"));
                assertEquals(List.of(2, 2, 0), counts);
            }

            // Report 2: Paid categories > 5000 -> Furniture 15000, Electronics 14000
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(statements.get(7))) {
                assertTrue(rs.next());
                assertEquals("Furniture", rs.getString("category"));
                assertEquals(15000.00, rs.getDouble("paid_revenue"), 0.01);
                assertTrue(rs.next());
                assertEquals("Electronics", rs.getString("category"));
                assertEquals(14000.00, rs.getDouble("paid_revenue"), 0.01);
                assertFalse(rs.next());
            }

            // Report 3: Alice=25000 (NOT 35000!), Bob=4000, Charlie=0
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(statements.get(8))) {
                assertTrue(rs.next());
                assertEquals("Alice", rs.getString("customer_name"));
                assertEquals(25000.00, rs.getDouble("total_paid_amount"), 0.01);
                assertEquals(3, rs.getInt("total_items"));

                assertTrue(rs.next());
                assertEquals("Bob", rs.getString("customer_name"));
                assertEquals(4000.00, rs.getDouble("total_paid_amount"), 0.01);
                assertEquals(1, rs.getInt("total_items"));

                assertTrue(rs.next());
                assertEquals("Charlie", rs.getString("customer_name"));
                assertEquals(0.00, rs.getDouble("total_paid_amount"), 0.01);
                assertEquals(0, rs.getInt("total_items"));
            }
        }
    }
}
