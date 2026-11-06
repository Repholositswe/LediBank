import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        BankAccount account1 = new BankAccount("Boledi", 98664633, 1000.80);
        BankAccount account2 = new BankAccount("Thabo", 12345678, 500.00);

        System.out.println("Welcome, " + account1.getAccountHolder() + "!");
        System.out.println("Account Number: " + account1.getAccountNumber());
        System.out.println("Current Balance: R" + account1.getBalance());


        while (true) {

            System.out.println("===== LEDI BANK =====");
            System.out.println("1. Deposit money");
            System.out.println("2. Withdraw money");
            System.out.println("3. Check balance");
            System.out.println("4. View transaction history");
            System.out.println("5. Transfer money");
            System.out.println("6. Logout");

            System.out.println("Select an option:");

            int choice;

            try {
                choice = scanner.nextInt();

            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
                continue;
            }

            System.out.println("You selected: " + choice);

            switch (choice) {

                case 1:
                    System.out.println("Enter amount to deposit:");
                    try {
                        System.out.println("Enter amount to deposit:");

                        double depositAmount = scanner.nextDouble();

                        account1.deposit(depositAmount);

                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Please enter a valid number.");
                        scanner.nextLine();
                    }
                    break;

                case 2:
                    try {
                        System.out.println("Enter amount to withdraw:");

                        double withdrawAmount = scanner.nextDouble();

                        account1.withdraw(withdrawAmount);

                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Invalid input! Please enter a number.");
                        scanner.nextLine();
                    }

                    break;

                case 3:
                    account1.checkBalance();
                    break;

                case 4:
                    account1.showTransactions();
                    break;

                case 5:

                    System.out.println("Enter recipient account number:");
                    int recipientNumber = scanner.nextInt();

                    if (recipientNumber == account2.getAccountNumber()) {

                        System.out.println("Enter amount to transfer:");
                        double amount = scanner.nextDouble();

                        account1.transfer(account2, amount);

                    } else {
                        System.out.println("Account not found!");
                    }

                    break;

                case 6:
                    System.out.println("Thank you for banking with us!");
                    return;

                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}