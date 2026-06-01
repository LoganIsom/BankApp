import java.util.ArrayList;
import java.util.List;

/**
 * Customer Class (Step 2)
 * Demonstrates encapsulation: private fields exposed via public getters/setters.
 * Each customer can hold multiple accounts.
 */
public class Customer {

    private String customerID;
    private String firstName;
    private String lastName;
    private List<Account> accounts;

    public Customer(String customerID, String firstName, String lastName) {
        this.customerID = customerID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.accounts = new ArrayList<>();
    }

    // Getters
    public String getCustomerID()  { return customerID; }
    public String getFirstName()   { return firstName; }
    public String getLastName()    { return lastName; }
    public List<Account> getAccounts() { return accounts; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public void removeAccount(Account account) {
        accounts.remove(account);
    }
}
