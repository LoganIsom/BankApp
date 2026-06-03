package com.bank.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

// @Document maps this class to the "customers" collection in MongoDB.
// MongoDB auto-generates a 24-char hex ObjectId for @Id fields of type String.
@Document(collection = "customers")
public class Customer {

    @Id
    private String id;

    private String name;
    private String email;

    // @Transient: NOT stored in MongoDB. The service layer populates this list
    // at query time by joining against the accounts collection.
    // @JsonManagedReference: tells Jackson to serialize this side of the
    // bidirectional relationship (and suppress Account.customer to avoid recursion).
    @Transient
    @JsonManagedReference
    private List<Account> accounts = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────────────────────

    public Customer() {}

    public Customer(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String        getId()       { return id; }
    public void          setId(String id) { this.id = id; }

    public String        getName()     { return name; }
    public void          setName(String name) { this.name = name; }

    public String        getEmail()    { return email; }
    public void          setEmail(String email) { this.email = email; }

    public List<Account> getAccounts() { return accounts; }
    public void          setAccounts(List<Account> accounts) { this.accounts = accounts; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public double getTotalBalance() {
        return accounts.stream()
                       .mapToDouble(Account::getBalance)
                       .sum();
    }
}
