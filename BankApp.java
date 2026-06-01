import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * BankApp — Main Program (Steps 6–13)
 *
 * Demonstrates:
 *   - Collection management (List<Customer>)
 *   - Seeded test data
 *   - Infinite console menu loop with switch-case
 *   - CRUD operations (Create, Read, Delete)
 *   - Polymorphic deposits / withdrawals
 *   - Inter-account transfers
 *   - Exception handling (FormatException, IllegalState, custom)
 *   - Receipt printing via ITransaction
 */
public class BankApp {

    // ── Core data store ──────────────────────────────────────────────────────
    private static List<Customer> customers = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        seedData();          // Step 6 — populate default data
        runMainMenu();       // Step 7 — start the infinite menu loop
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 6: Seed default customers and accounts
    // ─────────────────────────────────────────────────────────────────────────
    private static void seedData() {
        // Customer 1 — Alice
        Customer alice = new Customer("C001", "Alice", "Johnson");
        SavingsAccount aliceSavings =
                new SavingsAccount("ACC1001", alice, 1500.00, 0.03);
        alice.addAccount(aliceSavings);
        customers.add(alice);

        // Customer 2 — Bob
        Customer bob = new Customer("C002", "Bob", "Martinez");
        CheckingAccount bobChecking =
                new CheckingAccount("ACC1002", bob, 800.00, 500.00);
        SavingsAccount bobSavings =
                new SavingsAccount("ACC1003", bob, 2500.00, 0.025);
        bob.addAccount(bobChecking);
        bob.addAccount(bobSavings);
        customers.add(bob);

        // Customer 3 — Carol
        Customer carol = new Customer("C003", "Carol", "Williams");
        CheckingAccount carolChecking =
                new CheckingAccount("ACC1004", carol, 350.00, 200.00);
        carol.addAccount(carolChecking);
        customers.add(carol);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 7: Master console menu loop
    // ─────────────────────────────────────────────────────────────────────────
    private static void runMainMenu() {
        while (true) {
            clearScreen();
            printHeader();
            System.out.println("  ┌─────────────────────────────────────┐");
            System.out.println("  │           MAIN MENU                 │");
            System.out.println("  ├─────────────────────────────────────┤");
            System.out.println("  │  1)  Create Account                 │");
            System.out.println("  │  2)  View All Accounts              │");
            System.out.println("  │  3)  Deposit                        │");
            System.out.println("  │  4)  Withdraw                       │");
            System.out.println("  │  5)  Transfer                       │");
            System.out.println("  │  6)  Close Account                  │");
            System.out.println("  │  7)  Exit                           │");
            System.out.println("  └─────────────────────────────────────┘");
            System.out.print("\n  Enter choice: ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": createAccount();    break;
                case "2": viewAllAccounts();  break;
                case "3": depositFunds();     break;
                case "4": withdrawFunds();    break;
                case "5": transferFunds();    break;
                case "6": closeAccount();     break;
                case "7":
                    System.out.println("\n  Thank you for banking with us. Goodbye!\n");
                    return;
                default:
                    System.out.println("\n  ✘ Invalid option. Please choose 1–7.");
                    pause();
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 8a: CREATE account
    // ─────────────────────────────────────────────────────────────────────────
    private static void createAccount() {
        sectionHeader("CREATE ACCOUNT");
        try {
            System.out.print("  Customer ID (or press ENTER to create new customer): ");
            String cidInput = scanner.nextLine().trim();

            Customer customer;
            if (cidInput.isEmpty()) {
                // Create a brand new customer
                System.out.print("  First Name: ");
                String first = scanner.nextLine().trim();
                System.out.print("  Last Name : ");
                String last = scanner.nextLine().trim();

                if (first.isEmpty() || last.isEmpty()) {
                    throw new IllegalArgumentException("Name fields cannot be empty.");
                }

                String newID = "C" + String.format("%03d", customers.size() + 1);
                customer = new Customer(newID, first, last);
                customers.add(customer);
                System.out.printf("%n  ✔ New customer created — ID: %s%n", newID);
            } else {
                customer = findCustomerByID(cidInput);
                if (customer == null) {
                    System.out.println("  ✘ Customer ID not found.");
                    pause();
                    return;
                }
            }

            System.out.println("\n  Account type:");
            System.out.println("    1) Savings  (min balance $100, earns interest)");
            System.out.println("    2) Checking (overdraft protection available)");
            System.out.print("  Choose: ");
            String typeChoice = scanner.nextLine().trim();

            System.out.print("  Initial Deposit Amount: $");
            double initialBalance = parseAmount(scanner.nextLine().trim());

            String accNumber = "ACC" + (1000 + totalAccountCount() + 1);
            Account newAccount;

            if (typeChoice.equals("1")) {
                System.out.print("  Interest Rate (e.g. 0.03 for 3%): ");
                double rate = parseAmount(scanner.nextLine().trim());
                newAccount = new SavingsAccount(accNumber, customer, initialBalance, rate);
            } else if (typeChoice.equals("2")) {
                System.out.print("  Overdraft Limit: $");
                double limit = parseAmount(scanner.nextLine().trim());
                newAccount = new CheckingAccount(accNumber, customer, initialBalance, limit);
            } else {
                System.out.println("  ✘ Invalid account type.");
                pause();
                return;
            }

            customer.addAccount(newAccount);
            System.out.printf("%n  ✔ Account %s created successfully for %s.%n",
                    accNumber, customer.getFullName());

        } catch (NumberFormatException e) {
            System.out.println("\n  ✘ Invalid number format. Please enter numeric values.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  ✘ " + e.getMessage());
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 8b: READ — view all accounts
    // ─────────────────────────────────────────────────────────────────────────
    private static void viewAllAccounts() {
        sectionHeader("ALL ACCOUNTS");
        if (customers.isEmpty()) {
            System.out.println("  No customers found.");
        } else {
            for (Customer c : customers) {
                System.out.printf("%n  Customer: %s (ID: %s)%n",
                        c.getFullName(), c.getCustomerID());
                if (c.getAccounts().isEmpty()) {
                    System.out.println("    (no accounts)");
                } else {
                    for (Account a : c.getAccounts()) {
                        System.out.println("  " + a);
                    }
                }
            }
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 9a: DEPOSIT
    // ─────────────────────────────────────────────────────────────────────────
    private static void depositFunds() {
        sectionHeader("DEPOSIT");
        try {
            Account account = promptForAccount();
            if (account == null) return;

            System.out.print("  Amount to deposit: $");
            double amount = parseAmount(scanner.nextLine().trim());

            account.deposit(amount);
            account.printReceipt();   // Step 13 — ITransaction contract honored

        } catch (NumberFormatException e) {
            System.out.println("\n  ✘ Invalid amount format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n  ✘ " + e.getMessage());
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 9b: WITHDRAW (polymorphic — runtime picks Savings or Checking rules)
    // ─────────────────────────────────────────────────────────────────────────
    private static void withdrawFunds() {
        sectionHeader("WITHDRAW");
        try {
            Account account = promptForAccount();
            if (account == null) return;

            System.out.print("  Amount to withdraw: $");
            double amount = parseAmount(scanner.nextLine().trim());

            account.withdraw(amount);   // Polymorphism: correct rule chosen at runtime
            account.printReceipt();     // Step 13 — receipt via ITransaction

        } catch (NumberFormatException e) {
            System.out.println("\n  ✘ Invalid amount format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n  ✘ " + e.getMessage());
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 10: TRANSFER between accounts
    // ─────────────────────────────────────────────────────────────────────────
    private static void transferFunds() {
        sectionHeader("TRANSFER");
        try {
            System.out.print("  Source Account Number     : ");
            String srcNum = scanner.nextLine().trim();
            Account source = findAccountByNumber(srcNum);
            if (source == null) {
                System.out.println("  ✘ Source account not found.");
                pause();
                return;
            }

            System.out.print("  Destination Account Number: ");
            String dstNum = scanner.nextLine().trim();
            Account destination = findAccountByNumber(dstNum);
            if (destination == null) {
                System.out.println("  ✘ Destination account not found.");
                pause();
                return;
            }

            if (srcNum.equalsIgnoreCase(dstNum)) {
                System.out.println("  ✘ Source and destination cannot be the same account.");
                pause();
                return;
            }

            System.out.print("  Transfer Amount: $");
            double amount = parseAmount(scanner.nextLine().trim());

            // Attempt withdrawal first; only deposit if it succeeds
            source.withdraw(amount);
            destination.deposit(amount);

            System.out.printf("%n  ✔ Transfer of $%.2f complete.%n", amount);
            System.out.println("  Source Receipt:");
            source.lastTransactionType   = "TRANSFER OUT";
            source.lastTransactionAmount = amount;
            source.printReceipt();
            System.out.println("  Destination Receipt:");
            destination.lastTransactionType   = "TRANSFER IN";
            destination.lastTransactionAmount = amount;
            destination.printReceipt();

        } catch (NumberFormatException e) {
            System.out.println("\n  ✘ Invalid amount format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n  ✘ Transfer failed: " + e.getMessage());
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 11: CLOSE (delete) an account
    // ─────────────────────────────────────────────────────────────────────────
    private static void closeAccount() {
        sectionHeader("CLOSE ACCOUNT");
        try {
            System.out.print("  Account Number to close: ");
            String accNum = scanner.nextLine().trim();

            for (Customer c : customers) {
                for (Account a : new ArrayList<>(c.getAccounts())) {
                    if (a.getAccountNumber().equalsIgnoreCase(accNum)) {
                        System.out.printf("%n  Found: %s%n", a);
                        System.out.print("  Confirm close? (yes/no): ");
                        String confirm = scanner.nextLine().trim();
                        if (confirm.equalsIgnoreCase("yes")) {
                            c.removeAccount(a);
                            System.out.printf("%n  ✔ Account %s has been closed.%n", accNum);
                        } else {
                            System.out.println("  Operation cancelled.");
                        }
                        pause();
                        return;
                    }
                }
            }
            System.out.println("  ✘ Account not found.");

        } catch (Exception e) {
            System.out.println("\n  ✘ Error: " + e.getMessage());
        }
        pause();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helper: prompt user for an account number and locate the Account object
    // ─────────────────────────────────────────────────────────────────────────
    private static Account promptForAccount() {
        System.out.print("  Account Number: ");
        String num = scanner.nextLine().trim();
        Account account = findAccountByNumber(num);
        if (account == null) {
            System.out.println("  ✘ Account not found.");
            pause();
        }
        return account;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Lookup helpers
    // ─────────────────────────────────────────────────────────────────────────
    private static Account findAccountByNumber(String accNumber) {
        for (Customer c : customers) {
            for (Account a : c.getAccounts()) {
                if (a.getAccountNumber().equalsIgnoreCase(accNumber)) {
                    return a;
                }
            }
        }
        return null;
    }

    private static Customer findCustomerByID(String customerID) {
        for (Customer c : customers) {
            if (c.getCustomerID().equalsIgnoreCase(customerID)) return c;
        }
        return null;
    }

    private static int totalAccountCount() {
        int count = 0;
        for (Customer c : customers) count += c.getAccounts().size();
        return count;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 12: Exception-safe amount parser
    // ─────────────────────────────────────────────────────────────────────────
    private static double parseAmount(String input) {
        try {
            double value = Double.parseDouble(input);
            if (value < 0) throw new IllegalArgumentException("Amount cannot be negative.");
            return value;
        } catch (NumberFormatException e) {
            throw new NumberFormatException("'" + input + "' is not a valid number.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 13 / UI helpers — clean headers, clear screen, pause
    // ─────────────────────────────────────────────────────────────────────────
    private static void printHeader() {
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║      FIRST NATIONAL BANK OF JAVA         ║");
        System.out.println("  ║          Console Banking System          ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
    }

    private static void sectionHeader(String title) {
        System.out.println();
        System.out.println("  ─────────────────────────────────────────");
        System.out.printf( "   %s%n", title);
        System.out.println("  ─────────────────────────────────────────");
    }

    private static void clearScreen() {
        // ANSI escape — clears terminal on most systems
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void pause() {
        System.out.print("\n  Press ENTER to return to menu...");
        scanner.nextLine();
    }
}
