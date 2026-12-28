package service;

import model.Customer;
import model.BankAccount;

import repository.CustomerRepository;
import repository.AccountRepository;
import security.PasswordService;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.math.BigDecimal;

public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    // Constructor
    public CustomerService(
            CustomerRepository customerRepository,
            AccountRepository accountRepository) {

        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    // =====================================
    // REGISTER CUSTOMER
    // =====================================

    public Customer registerCustomer(
            String fullName,
            String idNumber,
            String phoneNumber,
            String email,
            String password) throws SQLException {

        // Validate required fields
        if (fullName == null || fullName.isBlank()
                || idNumber == null || idNumber.isBlank()
                || phoneNumber == null || phoneNumber.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "All fields are required!"
            );
        }

        // Check duplicate phone number
        if (customerRepository.phoneNumberExists(phoneNumber)) {

            throw new IllegalArgumentException(
                    "Cellphone number already registered!"
            );
        }

        // Check duplicate ID number
        if (customerRepository.idNumberExists(idNumber)) {

            throw new IllegalArgumentException(
                    "ID number already registered!"
            );
        }

        // Check duplicate email
        if (customerRepository.emailExists(email)) {

            throw new IllegalArgumentException(
                    "Email address already registered!"
            );
        }

        // Hash password
        String passwordHash =
                PasswordService.hashPassword(password);

        // Create bank account
        BankAccount account = new BankAccount(
                fullName,
                BigDecimal.ZERO
        );

        // Create customer
        Customer customer = new Customer(
                fullName,
                idNumber,
                phoneNumber,
                email,
                passwordHash,
                account
        );

        Connection conn = null;

        try {

            conn = DatabaseConnection.getConnection();

            // Start transaction
            conn.setAutoCommit(false);

            // Save bank account
            accountRepository.save(conn, account);

            // Save customer
            customerRepository.save(
                    conn,
                    customer,
                    account.getAccountNumber()
            );

            // Commit transaction
            conn.commit();

            System.out.println(
                    "Customer registration successful!"
            );

            return customer;

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }

            throw e;

        } finally {

            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
