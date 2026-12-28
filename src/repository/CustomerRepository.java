
package repository;

import database.DatabaseConnection;
import model.Customer;
import model.BankAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CustomerRepository {

    // ==========================================
    // CHECK IF PHONE NUMBER EXISTS
    // ==========================================

    public boolean phoneNumberExists(String phoneNumber)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE phone_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, phoneNumber.trim());

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }


    // ==========================================
    // CHECK IF ID NUMBER EXISTS
    // ==========================================

    public boolean idNumberExists(String idNumber)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE id_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, idNumber.trim());

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }


    // ==========================================
    // CHECK IF EMAIL EXISTS
    // ==========================================

    public boolean emailExists(String email)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }


    // ==========================================
    // FIND CUSTOMER USING PHONE NUMBER
    // ==========================================

    public Customer findByPhoneNumber(String phoneNumber)
            throws SQLException {

        String sql =
                "SELECT c.customer_id, c.full_name, " +
                        "c.id_number, c.phone_number, c.email, " +
                        "c.password_hash, a.account_number, a.balance " +
                        "FROM customers c " +
                        "JOIN accounts a " +
                        "ON c.account_number = a.account_number " +
                        "WHERE c.phone_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, phoneNumber.trim());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    // Create BankAccount object
                    BankAccount account = new BankAccount(
                            rs.getString("full_name"),
                            rs.getBigDecimal("balance")
                    );

                    account.setAccountNumber(
                            rs.getInt("account_number")
                    );

                    // Create Customer object
                    Customer customer = new Customer(
                            rs.getString("full_name"),
                            rs.getString("id_number"),
                            rs.getString("phone_number"),
                            rs.getString("email"),
                            rs.getString("password_hash"),
                            account
                    );

                    customer.setCustomerId(
                            rs.getInt("customer_id")
                    );

                    return customer;
                }
            }
        }

        return null;
    }


    // ==========================================
    // SAVE CUSTOMER
    // ==========================================

    public void save(
            Connection conn,
            Customer customer,
            int accountNumber) throws SQLException {

        String sql =
                "INSERT INTO customers " +
                        "(full_name, id_number, phone_number, email, " +
                        "password_hash, account_number) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, customer.getFullName());
            pst.setString(2, customer.getIdNumber());
            pst.setString(3, customer.getPhoneNumber());
            pst.setString(4, customer.getEmail());

            // Save the already-hashed password
            pst.setString(5, customer.getPasswordHash());

            pst.setInt(6, accountNumber);

            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {

                if (rs.next()) {
                    customer.setCustomerId(rs.getInt(1));
                } else {
                    throw new SQLException(
                            "Customer ID was not generated!"
                    );
                }
            }
        }
    }
}
