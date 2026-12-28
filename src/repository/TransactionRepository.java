

package repository;

import database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class TransactionRepository {

    // Save transaction to MySQL
    public void save(
            int accountNumber,
            String transactionType,
            java.math.BigDecimal amount,
            String description) throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(account_number, transaction_type, amount, transaction_date, description) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);
            pst.setString(2, transactionType);
            pst.setBigDecimal(3, amount);
            pst.setTimestamp(4, Timestamp.valueOf(
                    java.time.LocalDateTime.now()
            ));
            pst.setString(5, description);

            pst.executeUpdate();
        }
    }

    // Display transactions directly from MySQL
    public void showTransactions(int accountNumber) throws SQLException {

        String sql = "SELECT * FROM transactions " +
                "WHERE account_number = ? " +
                "ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            try (ResultSet rs = pst.executeQuery()) {

                System.out.println("===== TRANSACTION HISTORY =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("Transaction ID: "
                            + rs.getInt("transaction_id"));

                    System.out.println("Type: "
                            + rs.getString("transaction_type"));

                    System.out.println("Amount: R"
                            + rs.getBigDecimal("amount"));

                    System.out.println("Description: "
                            + rs.getString("description"));

                    System.out.println("--------------------------");
                }

                if (!found) {
                    System.out.println("No transactions found!");
                }
            }
        }
    }

    public void save(
            Connection conn,
            int accountNumber,
            String type,
            BigDecimal amount,
            String description) throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(account_number, transaction_type, amount, transaction_date, description) " +
                "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);
            pst.setString(2, type);
            pst.setBigDecimal(3, amount);
            pst.setString(4, description);

            pst.executeUpdate();
        }
    }

}
