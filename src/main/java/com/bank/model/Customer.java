package com.bank.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer Model
 *
 * Mirrors the BankApp Customer class with additions for REST:
 *   - Integer id         (auto-assigned by the data store)
 *   - String email       (new field required by the API brief)
 *   - @JsonManagedReference prevents infinite recursion when serialising
 *     the bidirectional Customer ↔ Account relationship to JSON.
 */
public class Customer {

    private Integer id;
    private String name;      // "FirstName LastName" — aligns with BankApp getFullName()
    private String email;

    @JsonManagedReference
    private List<Account> accounts = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────────────────────

    public Customer() {}

    public Customer(Integer id, String name, String email) {
        this.id    = id;
        this.name  = name;
        this.email = email;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer      getId()       { return id; }
    public void         setId(Integer id) { this.id = id; }

    public String       getName()     { return name; }
    public void         setName(String name) { this.name = name; }

    public String       getEmail()    { return email; }
    public void         setEmail(String email) { this.email = email; }

    public List<Account> getAccounts() { return accounts; }
    public void          setAccounts(List<Account> accounts) { this.accounts = accounts; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Total balance across every account this customer owns. */
    public double getTotalBalance() {
        return accounts.stream()
                       .mapToDouble(Account::getBalance)
                       .sum();
    }
}
