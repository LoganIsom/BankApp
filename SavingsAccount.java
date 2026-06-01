/**
 * SavingsAccount Class (Step 4)
 * Inherits from Account and enforces a $100 minimum balance rule on withdrawals.
 * Demonstrates inheritance and polymorphism.
 */
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.00;
    private double interestRate;

    public SavingsAccount(String accountNumber, Customer accountHolder,
                          double initialBalance, double interestRate) {
        super(accountNumber, accountHolder, initialBalance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() { return interestRate; }

    /**
     * Overridden withdraw: blocks the transaction if the resulting balance
     * would fall below the $100 minimum.
     */
    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new IllegalStateException(
                String.format("Withdrawal denied. Savings accounts must maintain a " +
                              "$%.2f minimum balance. Current balance: $%.2f",
                              MINIMUM_BALANCE, getBalance()));
        }
        setBalance(getBalance() - amount);
        lastTransactionType   = "WITHDRAWAL";
        lastTransactionAmount = amount;
        System.out.printf("%n  ✔ Withdrew $%.2f from account %s%n", amount, getAccountNumber());
    }

    /** Apply monthly interest to the account balance. */
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        setBalance(getBalance() + interest);
        System.out.printf("  Interest applied: $%.2f (%.1f%%)%n", interest, interestRate * 100);
    }

    @Override
    public String getAccountType() { return "SAVINGS"; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Interest Rate: %.1f%%", interestRate * 100);
    }
}
