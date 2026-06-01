import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract Account Class (Step 3)
 * Implements ITransaction and serves as the unified foundation for all account types.
 * Leverages abstraction and inheritance — cannot be instantiated directly.
 */
public abstract class Account implements ITransaction {

    private String accountNumber;
    private Customer accountHolder;
    private double balance;

    // Tracks the last transaction for the receipt
    protected String lastTransactionType = "";
    protected double lastTransactionAmount = 0.0;

    public Account(String accountNumber, Customer accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
    }

    // Getters
    public String getAccountNumber()   { return accountNumber; }
    public Customer getAccountHolder() { return accountHolder; }
    public double getBalance()         { return balance; }

    // Virtual deposit — subclasses may override if needed
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        balance += amount;
        lastTransactionType = "DEPOSIT";
        lastTransactionAmount = amount;
        System.out.printf("%n  ✔ Deposited $%.2f into account %s%n", amount, accountNumber);
    }

    // Abstract withdraw — each subclass enforces its own rules
    public abstract void withdraw(double amount);

    // Protected helper so subclasses can modify balance
    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // ITransaction implementation — prints a clean receipt
    @Override
    public void printReceipt() {
        String border = "═".repeat(46);
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println();
        System.out.println("  ╔" + border + "╗");
        System.out.println("  ║          FIRST NATIONAL BANK OF JAVA          ║");
        System.out.println("  ║              TRANSACTION RECEIPT               ║");
        System.out.println("  ╠" + border + "╣");
        System.out.printf( "  ║  Date/Time   : %-30s║%n", timestamp);
        System.out.printf( "  ║  Account #   : %-30s║%n", accountNumber);
        System.out.printf( "  ║  Holder      : %-30s║%n", accountHolder.getFullName());
        System.out.printf( "  ║  Type        : %-30s║%n", getAccountType());
        System.out.println("  ╠" + border + "╣");
        System.out.printf( "  ║  Transaction : %-30s║%n", lastTransactionType);
        System.out.printf( "  ║  Amount      : $%-29.2f║%n", lastTransactionAmount);
        System.out.printf( "  ║  New Balance : $%-29.2f║%n", balance);
        System.out.println("  ╚" + border + "╝");
        System.out.println();
    }

    // Each subclass identifies itself
    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("  [%s] Acct#: %s | Holder: %s | Balance: $%.2f",
                getAccountType(), accountNumber, accountHolder.getFullName(), balance);
    }
}
