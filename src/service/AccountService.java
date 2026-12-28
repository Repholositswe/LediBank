

package service;

import model.BankAccount;
import repository.AccountRepository;
import repository.TransactionRepository;
import database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class AccountService {

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;
    private NotificationService notificationService;

    // Constructor
    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            NotificationService notificationService) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
    }

    // ==========================================
    // DEPOSIT MONEY
    // ==========================================

    public void deposit(int accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        BankAccount account =
                accountRepository.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found!");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Add money to account balance
                account.deposit(amount);

                // Update account balance in database
                accountRepository.updateBalance(conn, account);

                // Save deposit transaction
                transactionRepository.save(
                        conn,
                        accountNumber,
                        "DEPOSIT",
                        amount,
                        "Money deposited"
                );

                // Send deposit notification
                notificationService.sendNotification(
                        conn,
                        accountNumber,
                        "Deposit Successful",
                        "Your account has been credited with R" + amount,
                        "DEPOSIT"
                );

                // Confirm all database changes
                conn.commit();

            } catch (Exception e) {

                // Undo changes if something goes wrong
                conn.rollback();

                throw e;
            }
        }
    }


    // ==========================================
    // WITHDRAW MONEY
    // ==========================================

    public void withdraw(int accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        BankAccount account =
                accountRepository.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found!");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Deduct money from account balance
                account.withdraw(amount);

                // Update account balance in database
                accountRepository.updateBalance(conn, account);

                // Save withdrawal transaction
                transactionRepository.save(
                        conn,
                        accountNumber,
                        "WITHDRAWAL",
                        amount,
                        "Money withdrawn"
                );

                // Send withdrawal notification
                notificationService.sendNotification(
                        conn,
                        accountNumber,
                        "Withdrawal Successful",
                        "R" + amount + " has been deducted from your account.",
                        "WITHDRAWAL"
                );

                // Confirm all database changes
                conn.commit();

            } catch (Exception e) {

                // Undo changes if something goes wrong
                conn.rollback();

                throw e;
            }
        }
    }


    // ==========================================
    // VALIDATE DEPOSIT OR WITHDRAWAL AMOUNT
    // ==========================================

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException("Invalid amount!");
        }
    }
}

