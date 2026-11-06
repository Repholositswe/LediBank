import java.util.ArrayList;

public class BankAccount {
    private String accountHolder;
    private int accountNumber;
    private double balance;
    private ArrayList<String> transactions = new ArrayList<>();


    // Constructor
    public BankAccount(String accountHolder, int accountNumber, double balance){
        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }


    // Deposit method
    public void deposit(double amount){
        balance = balance + amount;
        if (amount > 0){
           balance += amount;
           transactions.add(
                   String.format("Deposit: R%,.2f", amount)
           );
            System.out.println("Deposit successful!");
        }else {
            System.out.println("Invalid deposit amount!");
        }
    }

    // Withdraw method
    public void withdraw(double amount){
        if (amount <= 0){
            System.out.println("Invalid amount");
        } else if (amount > balance) {
            System.out.println("Insufficient funds");
        } else {
            balance -= amount;
            transactions.add(String.format("Withdrawal: R%,.2f", amount));
            System.out.println("Withdrawal successful!");
        }
    }

    // Check balance method
    public void checkBalance() {
        System.out.printf("Your current balance is: R%,.2f%n", balance);
    }


    // Transaction history method
    public void showTransactions() {

        System.out.println("===== TRANSACTION HISTORY =====");

        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");

        } else {
            for (String transaction : transactions) {
                System.out.println(transaction);
            }
        }
    }

    // Transfer method
    public void transfer(BankAccount recipient, double amount) {

        if (amount <= 0) {
            System.out.println("Invalid transfer amount!");

        } else if (amount > balance) {
            System.out.println("Insufficient funds!");

        } else {

            balance -= amount;
            recipient.balance += amount;

            transactions.add(
                    String.format("Transfer sent: R%,.2f to %s",
                            amount, recipient.accountHolder)
            );

            recipient.transactions.add(
                    String.format("Transfer received: R%,.2f from %s",
                            amount, accountHolder)
            );

            System.out.println("Transfer successful!");
        }
    }


    public String getAccountHolder() {
        return accountHolder;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }
}


