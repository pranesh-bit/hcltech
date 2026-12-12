package com.hcl.day24;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day24SqlCheckpointTest {

    private Connection connection;

    @BeforeEach
    void setUpDatabase() throws Exception {
        connection = DriverManager.getConnection("jdbc:h2:mem:day24_checkpoint;MODE=MySQL;DB_CLOSE_DELAY=-1");
        executeSqlScript(Path.of("sql/schema.sql"));
        executeSqlScript(Path.of("sql/seed.sql"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null && !connection.isClosed()) {
            try (Statement st = connection.createStatement()) {
                st.execute("DROP ALL OBJECTS");
            }
            connection.close();
        }
    }

    @Test
    void allTenCheckpointBusinessQueriesProduceExactExpectedResults() throws Exception {
        // Q1: Active products coverage between 500k and 1.5M -> 3 products (HLT-STD-500, MTR-COMP-10L, HLT-FAM-10L)
        List<String> q1Codes = queryColumn(
                "SELECT product_code FROM products WHERE active = TRUE AND coverage_limit BETWEEN 500000.00 AND 1500000.00 ORDER BY base_premium ASC",
                1);
        assertEquals(List.of("HLT-STD-500", "MTR-COMP-10L", "HLT-FAM-10L"), q1Codes);

        // Q2: Customers A% or P% in Bengaluru/Kochi/Chennai -> Aarav Sharma, Priya Nair
        List<String> q2Names = queryColumn(
                "SELECT full_name FROM customers WHERE (full_name LIKE 'A%' OR full_name LIKE 'P%') AND address IN ('Bengaluru','Kochi','Chennai') ORDER BY full_name",
                1);
        assertEquals(List.of("Aarav Sharma", "Priya Nair"), q2Names);

        // Q3: INNER JOIN returns all 5 policies
        assertEquals(5, queryCount("SELECT COUNT(*) FROM policies p INNER JOIN customers c ON p.customer_id=c.customer_id INNER JOIN products pr ON p.product_id=pr.product_id INNER JOIN quotes q ON p.quote_id=q.quote_id"));

        // Q4: LEFT JOIN finds Rohan Kulkarni with 0 policies
        List<String> zeroPolicyCustomers = queryColumn(
                "SELECT c.full_name FROM customers c LEFT JOIN policies p ON c.customer_id = p.customer_id WHERE p.policy_id IS NULL",
                1);
        assertEquals(List.of("Rohan Kulkarni"), zeroPolicyCustomers);

        // Q5: Category premiums -> LIFE=15000, MOTOR=15000, HEALTH=14000
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT pr.product_type, SUM(p.premium_amount) FROM products pr JOIN policies p ON pr.product_id=p.product_id GROUP BY pr.product_type ORDER BY pr.product_type")) {
            assertTrue(rs.next());
            assertEquals("HEALTH", rs.getString(1));
            assertEquals(0, BigDecimal.valueOf(14000.00).compareTo(rs.getBigDecimal(2)));
            assertTrue(rs.next());
            assertEquals("LIFE", rs.getString(1));
            assertEquals(0, BigDecimal.valueOf(15000.00).compareTo(rs.getBigDecimal(2)));
            assertTrue(rs.next());
            assertEquals("MOTOR", rs.getString(1));
            assertEquals(0, BigDecimal.valueOf(15000.00).compareTo(rs.getBigDecimal(2)));
        }

        // Q6: HAVING COUNT >= 2 -> POL-HLT-1001 (3 claims) and POL-MOT-1002 (2 claims)
        List<String> multiClaimPolicies = queryColumn(
                "SELECT p.policy_number FROM policies p JOIN claims cl ON p.policy_id=cl.policy_id GROUP BY p.policy_number HAVING COUNT(cl.claim_id) >= 2 ORDER BY COUNT(cl.claim_id) DESC",
                1);
        assertEquals(List.of("POL-HLT-1001", "POL-MOT-1002"), multiClaimPolicies);

        // Q7: Computed remaining coverage matches stored remaining_coverage for POL-HLT-1001 (150,000)
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT p.sum_insured - COALESCE((SELECT SUM(cl.approved_amount) FROM claims cl WHERE cl.policy_id = p.policy_id AND cl.status IN ('APPROVED','SETTLED')), 0) FROM policies p WHERE p.policy_number='POL-HLT-1001'")) {
            assertTrue(rs.next());
            assertEquals(0, BigDecimal.valueOf(150000.00).compareTo(rs.getBigDecimal(1)));
        }

        // Q8: Approved claim awaiting settlement -> CLM-1002
        List<String> pendingSettlement = queryColumn(
                "SELECT cl.claim_number FROM claims cl LEFT JOIN settlements s ON cl.claim_id = s.claim_id WHERE cl.status='APPROVED' AND s.settlement_id IS NULL",
                1);
        assertEquals(List.of("CLM-1002"), pendingSettlement);

        // Q9: View & non-inflated settled sums (HEALTH settled = 40,000; MOTOR settled = 30,000; LIFE = 0)
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT pr.product_type, COALESCE(SUM(sp.settled_amount), 0.00) FROM products pr JOIN policies p ON pr.product_id=p.product_id LEFT JOIN (SELECT cl.policy_id, SUM(s.amount_paid) AS settled_amount FROM claims cl JOIN settlements s ON cl.claim_id=s.claim_id WHERE s.status='COMPLETED' GROUP BY cl.policy_id) sp ON p.policy_id=sp.policy_id GROUP BY pr.product_type ORDER BY pr.product_type")) {
            assertTrue(rs.next());
            assertEquals("HEALTH", rs.getString(1));
            assertEquals(0, BigDecimal.valueOf(40000.00).compareTo(rs.getBigDecimal(2)));
            assertTrue(rs.next());
            assertEquals("LIFE", rs.getString(1));
            assertEquals(0, BigDecimal.ZERO.compareTo(rs.getBigDecimal(2)));
            assertTrue(rs.next());
            assertEquals("MOTOR", rs.getString(1));
            assertEquals(0, BigDecimal.valueOf(30000.00).compareTo(rs.getBigDecimal(2)));
        }

        // Q10: Reporting view returns 5 policies
        assertEquals(5, queryCount("SELECT COUNT(*) FROM vw_policy_claim_summary"));
    }

    @Test
    void transactionCommitAndRollbackPreserveAcidAtomicity() throws Exception {
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement insertSettlement = connection.prepareStatement(
                    "INSERT INTO settlements (claim_id, amount_paid, payment_reference, status) VALUES (2, 60000.00, 'SET-PAY-TEST', 'COMPLETED')")) {
                insertSettlement.executeUpdate();
            }
            // Force duplicate PK/UNIQUE failure to trigger ROLLBACK
            assertThrows(SQLException.class, () -> {
                try (PreparedStatement dup = connection.prepareStatement(
                        "INSERT INTO settlements (claim_id, amount_paid, payment_reference, status) VALUES (1, 100.00, 'SET-PAY-DUP', 'COMPLETED')")) {
                    dup.executeUpdate();
                }
            });
            connection.rollback();
        } finally {
            connection.setAutoCommit(true);
        }

        // After rollback, settlements count remains 2 and CLM-1002 remains APPROVED
        assertEquals(2, queryCount("SELECT COUNT(*) FROM settlements"));
        assertEquals(List.of("APPROVED"), queryColumn("SELECT status FROM claims WHERE claim_number='CLM-1002'", 1));
    }

    private void executeSqlScript(Path path) throws Exception {
        String content = Files.readString(path);
        for (String rawStatement : content.split(";")) {
            String trimmed = rawStatement.strip();
            if (trimmed.isEmpty()) {
                continue;
            }
            try (Statement st = connection.createStatement()) {
                st.execute(trimmed);
            }
        }
    }

    private List<String> queryColumn(String sql, int colIndex) throws SQLException {
        List<String> values = new ArrayList<>();
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                values.add(rs.getString(colIndex));
            }
        }
        return values;
    }

    private int queryCount(String sql) throws SQLException {
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }
}
