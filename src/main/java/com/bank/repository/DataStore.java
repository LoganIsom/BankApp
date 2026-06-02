package com.bank.repository;

import com.bank.model.Account;
import com.bank.model.Customer;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DataStore — In-Memory Repository
 *
 * Holds the master List<Customer> and List<Account> collections for the entire
 * application lifetime. Mirrors the static collections in BankApp.java but
 * exposes them through a Spring-managed singleton bean.
 *
 * Seed data matches the BankApp console app exactly:
 *   Alice Johnson  → ACC1001 SAVINGS   $1,500
 *   Bob Martinez   → ACC1002 CHECKING  $800  + ACC1003 SAVINGS $2,500
 *   Carol Williams → ACC1004 CHECKING  $350
 *
 * ID sequences start from 5 / 5 so new records don't collide with seeds.
 */
@Repository
public class DataStore {

    // ── Auto-increment ID counters ─────────────────────────────────────────────
    private final AtomicInteger customerIdSeq = new AtomicInteger(4);
    private final AtomicInteger accountIdSeq  = new AtomicInteger(5);

    // ── Master collections ────────────────────────────────────────────────────
    private final List<Customer> customers = new ArrayList<>();
    private final List<Account>  accounts  = new ArrayList<>();

    // ── Constructor: seed matching BankApp ────────────────────────────────────
    public DataStore() {
        // --- Customer 1: Alice Johnson ---
        Customer alice = new Customer(1, "Alice Johnson", "alice.johnson@bank.com");
        Account aliceSav = new Account(1, "ACC1001", "SAVINGS", 1500.00, alice);
        alice.getAccounts().add(aliceSav);

        // --- Customer 2: Bob Martinez ---
        Customer bob = new Customer(2, "Bob Martinez", "bob.martinez@bank.com");
        Account bobChk = new Account(2, "ACC1002", "CHECKING", 800.00, bob);
        Account bobSav = new Account(3, "ACC1003", "SAVINGS",  2500.00, bob);
        bob.getAccounts().add(bobChk);
        bob.getAccounts().add(bobSav);

        // --- Customer 3: Carol Williams ---
        Customer carol = new Customer(3, "Carol Williams", "carol.williams@bank.com");
        Account carolChk = new Account(4, "ACC1004", "CHECKING", 350.00, carol);
        carol.getAccounts().add(carolChk);

        customers.addAll(List.of(alice, bob, carol));
        accounts.addAll(List.of(aliceSav, bobChk, bobSav, carolChk));
    }

    // ── Accessors ─────────────────────────────────────────────────────────────
    public List<Customer> getCustomers() { return customers; }
    public List<Account>  getAccounts()  { return accounts; }

    public int nextCustomerId() { return customerIdSeq.incrementAndGet(); }
    public int nextAccountId()  { return accountIdSeq.incrementAndGet(); }
}
