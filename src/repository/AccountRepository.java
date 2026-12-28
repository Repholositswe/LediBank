
package repository;

import model.BankAccount;
import database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountRepository {

    // Save a new bank account using an existing connection
    public void save(
            Connection conn,
            BankAccount account) throws SQLException {

        String sql = "INSERT INTO accounts " +
                "(account_holder, balance) VALUES (?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(
                sql,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, account.getAccountHolder());
            pst.setBigDecimal(2, account.getBalance());

            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {

                if (rs.next()) {

                    int accountNumber = rs.getInt(1);

                    account.setAccountNumber(accountNumber);

                } else {

                    throw new SQLException(
                            "Account number was not generated!"
                    );
                }
            }
        }
    }
    // Find account using account number
    public BankAccount findByAccountNumber(int accountNumber)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    BankAccount account = new BankAccount(
                            rs.getString("account_holder"),
                            rs.getBigDecimal("balance")
                    );

                    account.setAccountNumber(
                            rs.getInt("account_number")
                    );

                    return account;
                }
            }
        }

        return null;
    }


    public void updateBalance(
            Connection conn,
            BankAccount account) throws SQLException {

        String sql = "UPDATE accounts SET balance = ? " +
                "WHERE account_number = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setBigDecimal(1, account.getBalance());
            pst.setInt(2, account.getAccountNumber());

            int rows = pst.executeUpdate();

            if (rows != 1) {
                throw new SQLException("Account not found!");
            }
        }
    }

    public BigDecimal findBalanceByAccountNumber(int accountNumber)
            throws SQLException {

        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }

        throw new SQLException("Account not found!");
    }

}
