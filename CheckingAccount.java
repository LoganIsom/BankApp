/**
 * CheckingAccount Class (Step 5)
 * Inherits from Account and allows overdrafts up to a set limit.
 * Demonstrates polymorphic flexibility — same Withdraw call, different rules.
 */
public class CheckingAccount extends Account {

    private double overdraftLimit;

    public CheckingAccount(String accountNumber, Customer accountHolder,
                           double initialBalance, double overdraftLimit) {
        super(accountNumber, accountHolder, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() { return overdraftLimit; }

    /**
     * Overridden withdraw: allows the balance to go negative as long as
     * it stays within the overdraft limit.
     */
    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < -overdraftLimit) {
            throw new IllegalStateException(
                String.format("Withdrawal denied. Exceeds overdraft limit of $%.2f. " +
                              "Current balance: $%.2f",
                              overdraftLimit, getBalance()));
        }
        setBalance(getBalance() - amount);
        lastTransactionType   = "WITHDRAWAL";
        lastTransactionAmount = amount;
        System.out.printf("%n  ✔ Withdrew $%.2f from account %s%n", amount, getAccountNumber());

        if (getBalance() < 0) {
            System.out.printf("  ⚠ Account is in overdraft. Balance: $%.2f%n", getBalance());
        }
    }

    @Override
    public String getAccountType() { return "CHECKING"; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Overdraft Limit: $%.2f", overdraftLimit);
    }
}
