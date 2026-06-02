package com.bank.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

/**
 * Account Model
 *
 * Flat representation that bridges the BankApp abstract Account hierarchy
 * (SavingsAccount / CheckingAccount) to a single REST-friendly entity.
 *
 * accountType → "SAVINGS" | "CHECKING"   (matches BankApp getAccountType())
 * accountNumber format: "ACC" + padded id — keeps numbering in sync with BankApp.
 *
 * @JsonBackReference prevents infinite JSON recursion on the Customer side.
 */
public class Account {

    private Integer  id;
    private String   accountNumber;
    private String   accountType;   // "SAVINGS" or "CHECKING"
    private double   balance;
    private Integer  customerId;    // Foreign-key reference to owning Customer

    @JsonBackReference
    private Customer customer;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Account() {}

    public Account(Integer id, String accountNumber, String accountType,
                   double balance, Customer customer) {
        this.id            = id;
        this.accountNumber = accountNumber;
        this.accountType   = accountType;
        this.balance       = balance;
        this.customer      = customer;
        this.customerId    = customer != null ? customer.getId() : null;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer  getId()            { return id; }
    public void     setId(Integer id)  { this.id = id; }

    public String   getAccountNumber()              { return accountNumber; }
    public void     setAccountNumber(String n)      { this.accountNumber = n; }

    public String   getAccountType()                { return accountType; }
    public void     setAccountType(String t)        { this.accountType = t; }

    public double   getBalance()                    { return balance; }
    public void     setBalance(double balance)      { this.balance = balance; }

    public Integer  getCustomerId()                 { return customerId; }
    public void     setCustomerId(Integer id)       { this.customerId = id; }

    public Customer getCustomer()                   { return customer; }
    public void     setCustomer(Customer customer)  {
        this.customer   = customer;
        this.customerId = customer != null ? customer.getId() : null;
    }
}
