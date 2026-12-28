package model;

import java.math.BigDecimal;

public class BankAccount {

    private final String accountHolder;
    private int accountNumber;
    private BigDecimal balance;

    // Create a bank account
    public BankAccount(String accountHolder, BigDecimal balance) {

        if (accountHolder == null || accountHolder.isBlank()) {
            throw new IllegalArgumentException("Invalid account holder!");
        }

        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid balance!");
        }

        this.accountHolder = accountHolder;
        this.balance = balance;
    }

    // Set account number after saving to database
    public void setAccountNumber(int accountNumber) {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException("Invalid account number!");
        }

        this.accountNumber = accountNumber;
    }

    // Deposit money
    public void deposit(BigDecimal amount) {

        validateAmount(amount);

        balance = balance.add(amount);
    }

    // Withdraw money
    public void withdraw(BigDecimal amount) {

        validateAmount(amount);

        if (amount.compareTo(balance) > 0) {
            throw new IllegalStateException("Insufficient funds!");
        }

        balance = balance.subtract(amount);
    }

    // Validate money amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount!");
        }
    }

    // Getters
    public String getAccountHolder() {
        return accountHolder;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
