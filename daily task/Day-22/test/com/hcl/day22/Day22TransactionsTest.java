package com.hcl.day22;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class Day22TransactionsTest {

    private String newDbUrl(String name) {
        return "jdbc:h2:mem:" + name + "_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    }

    private void executeSqlFile(Connection conn, Path path) throws Exception {
        String raw = Files.readString(path).replaceAll("(?m)^--.*$", "");
        for (String stmt : raw.split(";")) {
            String sql = stmt.trim();
            if (sql.isEmpty()) continue;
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
    void commitForcedRollbackAndSavepointWorkAtomically() throws Exception {
        String url = newDbUrl("day22_acid");
        try (Connection conn = DriverManager.getConnection(url)) {
            executeSqlFile(conn, Path.of("sql/bank_schema.sql"));
            executeSqlFile(conn, Path.of("sql/bank_seed.sql"));
            executeSqlFile(conn, Path.of("sql/transactions.sql"));

            // Alice: 50000 - 5000 (committed) - 10000 (rolled back) = 45000
            assertEquals(45000.00, getBalance(conn, 1), 0.01);
            // Bob: 20000 + 5000 - 2000 = 23000
            assertEquals(23000.00, getBalance(conn, 2), 0.01);
            // Charlie: 10000 + 2000 (+99999 rolled back to SAVEPOINT) = 12000
            assertEquals(12000.00, getBalance(conn, 3), 0.01);

            // Total bank balance invariant preserved: 45000 + 23000 + 12000 = 80000
            assertEquals(80000.00, getBalance(conn, 1) + getBalance(conn, 2) + getBalance(conn, 3), 0.01);
        }
    }

    @Test
    void twoSessionLostUpdateFixedWithSelectForUpdate() throws Exception {
        // Part A: Demonstrate Lost Update when two sessions read without locking
        String urlLost = newDbUrl("day22_lost_update");
        try (Connection setup = DriverManager.getConnection(urlLost)) {
            executeSqlFile(setup, Path.of("sql/bank_schema.sql"));
            executeSqlFile(setup, Path.of("sql/bank_seed.sql"));
        }

        try (Connection s1 = DriverManager.getConnection(urlLost);
             Connection s2 = DriverManager.getConnection(urlLost)) {
            s1.setAutoCommit(false);
            s2.setAutoCommit(false);

            // Both sessions read Alice's initial 50,000 balance BEFORE either writes
            double s1Read = getBalance(s1, 1);
            double s2Read = getBalance(s2, 1);

            try (PreparedStatement ps1 = s1.prepareStatement("UPDATE accounts SET balance = ? WHERE account_id = 1")) {
                ps1.setDouble(1, s1Read - 1000.00);
                ps1.executeUpdate();
            }
            s1.commit();

            // Session 2 overwrites using its stale read -> Lost Update (48,000 lost; ends at 49,000!)
            try (PreparedStatement ps2 = s2.prepareStatement("UPDATE accounts SET balance = ? WHERE account_id = 1")) {
                ps2.setDouble(1, s2Read - 1000.00);
                ps2.executeUpdate();
            }
            s2.commit();

            assertEquals(49000.00, getBalance(s1, 1), 0.01, "Lost update leaves 49,000 instead of 48,000");
        }

        // Part B: Fix Lost Update with SELECT ... FOR UPDATE across two concurrent sessions
        String urlSafe = newDbUrl("day22_for_update");
        try (Connection setup = DriverManager.getConnection(urlSafe)) {
            executeSqlFile(setup, Path.of("sql/bank_schema.sql"));
            executeSqlFile(setup, Path.of("sql/bank_seed.sql"));
        }

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch s1Locked = new CountDownLatch(1);
        try {
            Future<Double> f1 = pool.submit(() -> {
                try (Connection c1 = DriverManager.getConnection(urlSafe)) {
                    c1.setAutoCommit(false);
                    double bal = getBalanceForUpdate(c1, 1);
                    s1Locked.countDown();
                    Thread.sleep(150);
                    try (PreparedStatement ps = c1.prepareStatement("UPDATE accounts SET balance = ? WHERE account_id = 1")) {
                        ps.setDouble(1, bal - 1000.00);
                        ps.executeUpdate();
                    }
                    c1.commit();
                    return bal - 1000.00;
                }
            });

            Future<Double> f2 = pool.submit(() -> {
                s1Locked.await(3, TimeUnit.SECONDS);
                try (Connection c2 = DriverManager.getConnection(urlSafe)) {
                    c2.setAutoCommit(false);
                    // Blocks until c1 commits, then reads updated 49,000.00!
                    double bal = getBalanceForUpdate(c2, 1);
                    try (PreparedStatement ps = c2.prepareStatement("UPDATE accounts SET balance = ? WHERE account_id = 1")) {
                        ps.setDouble(1, bal - 1000.00);
                        ps.executeUpdate();
                    }
                    c2.commit();
                    return bal - 1000.00;
                }
            });

            f1.get(5, TimeUnit.SECONDS);
            f2.get(5, TimeUnit.SECONDS);
        } finally {
            pool.shutdown();
        }

        try (Connection verify = DriverManager.getConnection(urlSafe)) {
            assertEquals(48000.00, getBalance(verify, 1), 0.01,
                    "SELECT ... FOR UPDATE prevents lost update and yields 48,000.00");
        }
    }

    private double getBalance(Connection conn, int accountId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT balance FROM accounts WHERE account_id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getDouble(1);
            }
        }
    }

    private double getBalanceForUpdate(Connection conn, int accountId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getDouble(1);
            }
        }
    }
}
