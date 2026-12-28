import model.BankAccount;
import model.Customer;

import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.NotificationService;

import service.AccountService;
import service.CustomerService;

import java.util.Scanner;
import java.math.BigDecimal;
import java.util.InputMismatchException;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // =====================================
        // CREATE REPOSITORIES
        // =====================================

        CustomerRepository customerRepository =
                new CustomerRepository();

        AccountRepository accountRepository =
                new AccountRepository();

        TransactionRepository transactionRepository =
                new TransactionRepository();

        // =====================================
        // CREATE SERVICES
        // =====================================

        CustomerService customerService =
                new CustomerService(
                        customerRepository,
                        accountRepository
                );

        NotificationService notificationService =
                new NotificationService();

        AccountService accountService = new AccountService(
                accountRepository,
                transactionRepository,
                notificationService
        );

        // =====================================
        // MAIN MENU
        // =====================================

        while (true) {

            System.out.println("\n===== LEDI BANK =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");

            System.out.print("Select an option: ");

            int choice;

            try {

                choice = scanner.nextInt();
                scanner.nextLine();

            } catch (InputMismatchException e) {

                System.out.println("Invalid input! Enter a number.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {

                // =====================================
                // LOGIN
                // =====================================

                case 1:

                    System.out.println("\n===== CUSTOMER LOGIN =====");

                    System.out.print("Enter cellphone number: ");
                    String phoneNumber = scanner.nextLine();

                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();

                    Customer customer = null;

                    try {

                        customer =
                                customerRepository.findByPhoneNumber(
                                        phoneNumber
                                );

                    } catch (Exception e) {

                        System.out.println(
                                "Could not retrieve customer."
                        );

                        e.printStackTrace();
                    }

                    if (customer != null &&
                            customer.login(phoneNumber, password)) {

                        System.out.println("\nWelcome, "
                                + customer.getFullName() + "!");

                        BankAccount activeAccount =
                                customer.getAccount();

                        System.out.println("Account Number: "
                                + activeAccount.getAccountNumber());

                        try {

                            BigDecimal balance =
                                    accountRepository.findBalanceByAccountNumber(
                                            activeAccount.getAccountNumber()
                                    );

                            System.out.printf(
                                    "Current Balance: R%,.2f%n",
                                    balance
                            );

                        } catch (Exception e) {

                            System.out.println(
                                    "Could not retrieve account balance."
                            );
                        }

                        // =====================================
                        // CUSTOMER MENU
                        // =====================================

                        boolean loggedIn = true;

                        while (loggedIn) {

                            System.out.println("\n===== LEDI BANK =====");
                            System.out.println("1. Deposit money");
                            System.out.println("2. Withdraw money");
                            System.out.println("3. Check balance");
                            System.out.println("4. View transaction history");
                            System.out.println("5. Transfer money");
                            System.out.println("6. Logout");

                            System.out.print("Select an option: ");

                            int menuChoice;

                            try {

                                menuChoice = scanner.nextInt();
                                scanner.nextLine();

                            } catch (InputMismatchException e) {

                                System.out.println("Invalid input!");
                                scanner.nextLine();
                                continue;
                            }

                            switch (menuChoice) {

                                // =====================================
                                // DEPOSIT
                                // =====================================

                                case 1:

                                    System.out.print(
                                            "Enter deposit amount: R"
                                    );

                                    try {

                                        BigDecimal amount =
                                                new BigDecimal(
                                                        scanner.nextLine().trim()
                                                );

                                        accountService.deposit(
                                                activeAccount.getAccountNumber(),
                                                amount
                                        );

                                        System.out.println(
                                                "Deposit successful!"
                                        );

                                    } catch (NumberFormatException e) {

                                        System.out.println(
                                                "Invalid deposit amount!"
                                        );

                                    } catch (Exception e) {

                                        System.out.println(
                                                "Deposit failed: "
                                                        + e.getMessage()
                                        );
                                    }

                                    break;

                                // =====================================
                                // WITHDRAW
                                // =====================================

                                case 2:

                                    System.out.print(
                                            "Enter withdrawal amount: R"
                                    );

                                    try {

                                        BigDecimal amount =
                                                new BigDecimal(
                                                        scanner.nextLine().trim()
                                                );

                                        accountService.withdraw(
                                                activeAccount.getAccountNumber(),
                                                amount
                                        );

                                        System.out.println(
                                                "Withdrawal successful!"
                                        );

                                    } catch (NumberFormatException e) {

                                        System.out.println(
                                                "Invalid withdrawal amount!"
                                        );

                                    } catch (Exception e) {

                                        System.out.println(
                                                "Withdrawal failed: "
                                                        + e.getMessage()
                                        );
                                    }

                                    break;

                                // =====================================
                                // CHECK BALANCE
                                // =====================================

                                case 3:

                                    try {

                                        BigDecimal balance =
                                                accountRepository.findBalanceByAccountNumber(
                                                        activeAccount.getAccountNumber()
                                                );

                                        System.out.printf(
                                                "Your current balance is: R%,.2f%n",
                                                balance
                                        );

                                    } catch (Exception e) {

                                        System.out.println(
                                                "Could not retrieve balance."
                                        );
                                    }

                                    break;

                                // =====================================
                                // TRANSACTION HISTORY
                                // =====================================

                                case 4:

                                    try {

                                        transactionRepository.showTransactions(
                                                activeAccount.getAccountNumber()
                                        );

                                    } catch (Exception e) {

                                        System.out.println(
                                                "Could not retrieve transaction history."
                                        );
                                    }

                                    break;

                                // =====================================
                                // TRANSFER
                                // =====================================

                                case 5:

                                    System.out.println(
                                            "Transfer functionality is not yet connected."
                                    );

                                    break;

                                // =====================================
                                // LOGOUT
                                // =====================================

                                case 6:

                                    System.out.println(
                                            "Goodbye, "
                                                    + customer.getFullName() + "!"
                                    );

                                    loggedIn = false;

                                    break;

                                default:

                                    System.out.println("Invalid option!");
                            }
                        }

                    } else {

                        System.out.println(
                                "Invalid cellphone number or password!"
                        );
                    }

                    break;

                // =====================================
                // REGISTER
                // =====================================

                case 2:

                    System.out.println(
                            "\n===== CUSTOMER REGISTRATION ====="
                    );

                    System.out.print("Enter your full name: ");
                    String fullName = scanner.nextLine();

                    System.out.print("Enter your South African ID number: ");
                    String idNumber = scanner.nextLine();

                    System.out.print("Enter your cellphone number: ");
                    String newPhoneNumber = scanner.nextLine();

                    System.out.print("Enter your email address: ");
                    String email = scanner.nextLine();

                    System.out.print("Create a password: ");
                    String newPassword = scanner.nextLine();

                    if (fullName.isBlank() ||
                            idNumber.isBlank() ||
                            newPhoneNumber.isBlank() ||
                            email.isBlank() ||
                            newPassword.isBlank()) {

                        System.out.println(
                                "All fields are required!"
                        );

                    } else {

                        try {

                            Customer newCustomer =
                                    customerService.registerCustomer(
                                            fullName,
                                            idNumber,
                                            newPhoneNumber,
                                            email,
                                            newPassword
                                    );

                            if (newCustomer != null) {

                                System.out.println(
                                        "\nWelcome to LEDI BANK, "
                                                + newCustomer.getFullName() + "!"
                                );

                                System.out.println(
                                        "Your account number is: "
                                                + newCustomer.getAccount()
                                                .getAccountNumber()
                                );

                            } else {

                                System.out.println(
                                        "Registration unsuccessful."
                                );
                            }

                        } catch (Exception e) {

                            System.out.println(
                                    "Registration failed: "
                                            + e.getMessage()
                            );
                        }
                    }

                    break;

                // =====================================
                // EXIT
                // =====================================

                case 3:

                    System.out.println(
                            "Thank you for banking with LEDI BANK!"
                    );

                    scanner.close();
                    return;

                default:

                    System.out.println("Invalid option!");
            }
        }
    }
}
