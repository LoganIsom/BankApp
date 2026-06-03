package com.bank.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

// Stored in its own "accounts" collection. customerId holds the String ObjectId
// of the owning Customer document — MongoDB's equivalent of a foreign key.
@Document(collection = "accounts")
public class Account {

    @Id
    private String id;

    private String accountNumber;
    private String accountType;   // "SAVINGS" or "CHECKING"
    private double balance;

    // The actual stored reference — a String pointing to Customer._id
    private String customerId;

    // @Transient: NOT stored in MongoDB. Set by the service layer so that
    // the JSON serializer can walk the bidirectional relationship.
    // @JsonBackReference: suppresses this field during serialization to
    // prevent infinite recursion (Customer → accounts → customer → ...).
    @Transient
    @JsonBackReference
    private Customer customer;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Account() {}

    public Account(String accountNumber, String accountType, double balance, String customerId) {
        this.accountNumber = accountNumber;
        this.accountType   = accountType;
        this.balance       = balance;
        this.customerId    = customerId;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String   getId()            { return id; }
    public void     setId(String id)   { this.id = id; }

    public String   getAccountNumber()              { return accountNumber; }
    public void     setAccountNumber(String n)      { this.accountNumber = n; }

    public String   getAccountType()                { return accountType; }
    public void     setAccountType(String t)        { this.accountType = t; }

    public double   getBalance()                    { return balance; }
    public void     setBalance(double balance)      { this.balance = balance; }

    public String   getCustomerId()                 { return customerId; }
    public void     setCustomerId(String id)        { this.customerId = id; }

    public Customer getCustomer()                   { return customer; }
    public void     setCustomer(Customer customer)  { this.customer = customer; }
}
