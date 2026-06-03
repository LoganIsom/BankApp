package com.bank.repository;

import com.bank.model.Account;
import com.bank.model.Customer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Seeds both MongoDB collections on first boot.
// Unlike JPA (which cascades saves through relationships), MongoDB requires
// explicit saves for each collection. We save customers first to get their
// auto-generated ObjectIds, then reference those IDs when saving accounts.
@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final AccountRepository  accountRepository;

    public DataInitializer(CustomerRepository customerRepository,
                           AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository  = accountRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            return; // already seeded — skip to avoid duplicates on restart
        }

        // Step 1: save customers → MongoDB assigns each a String ObjectId
        Customer alice = customerRepository.save(new Customer("Alice Johnson",  "alice.johnson@bank.com"));
        Customer bob   = customerRepository.save(new Customer("Bob Martinez",   "bob.martinez@bank.com"));
        Customer carol = customerRepository.save(new Customer("Carol Williams", "carol.williams@bank.com"));

        // Step 2: save accounts, referencing the ObjectIds from Step 1
        accountRepository.saveAll(List.of(
                new Account("ACC1001", "SAVINGS",  1500.00, alice.getId()),
                new Account("ACC1002", "CHECKING",  800.00, bob.getId()),
                new Account("ACC1003", "SAVINGS",  2500.00, bob.getId()),
                new Account("ACC1004", "CHECKING",  350.00, carol.getId())
        ));

        System.out.println("MongoDB seeded: 3 customers, 4 accounts.");
    }
}
