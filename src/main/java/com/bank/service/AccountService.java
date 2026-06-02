package com.bank.service;

import com.bank.dto.Dtos.CreateAccountRequest;
import com.bank.dto.Dtos.UpdateAccountRequest;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.DataStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AccountService — Business Logic Layer
 *
 * Mirrors BankApp account operations (create, deposit/balance update, delete)
 * but adapted for REST. Account type rules (SavingsAccount / CheckingAccount)
 * are recorded in the accountType field; the full rule enforcement lives in the
 * console BankApp — here we manage the data.
 */
@Service
public class AccountService {

    private final DataStore       dataStore;
    private final CustomerService customerService;

    public AccountService(DataStore dataStore, CustomerService customerService) {
        this.dataStore       = dataStore;
        this.customerService = customerService;
    }

    // ── GET all ───────────────────────────────────────────────────────────────
    public List<Account> getAllAccounts() {
        return dataStore.getAccounts();
    }

    // ── GET by ID ─────────────────────────────────────────────────────────────
    public Account getAccountById(int id) {
        return dataStore.getAccounts().stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    // ── GET search by customer name ───────────────────────────────────────────
    public List<Account> searchByCustomerName(String name) {
        String lower = name.toLowerCase();
        return dataStore.getAccounts().stream()
                .filter(a -> a.getCustomer() != null &&
                             a.getCustomer().getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // ── POST create ───────────────────────────────────────────────────────────
    public Account createAccount(CreateAccountRequest req) {
        // Validate customer exists first
        Customer customer = customerService.getCustomerById(req.getCustomerId());

        int newId = dataStore.nextAccountId();
        // Account number format matches BankApp: "ACC" + 4-digit padded id
        String accNumber = "ACC" + String.format("%04d", 1000 + newId);

        Account account = new Account(
                newId,
                accNumber,
                req.getAccountType().toUpperCase(),
                req.getBalance(),
                customer
        );

        // Link account to the customer (bidirectional)
        customer.getAccounts().add(account);
        dataStore.getAccounts().add(account);

        return account;
    }

    // ── PUT update ────────────────────────────────────────────────────────────
    public Account updateAccount(int id, UpdateAccountRequest req) {
        Account account = getAccountById(id);

        if (req.getAccountType() != null) {
            account.setAccountType(req.getAccountType().toUpperCase());
        }
        if (req.getBalance() != null) {
            if (req.getBalance() < 0) {
                throw new IllegalArgumentException("Balance cannot be negative.");
            }
            account.setBalance(req.getBalance());
        }
        return account;
    }

    // ── POST deposit ─────────────────────────────────────────────────────────
    public Account deposit(int id, double amount) {
        Account account = getAccountById(id);
        account.setBalance(account.getBalance() + amount);
        return account;
    }

    // ── POST withdraw ─────────────────────────────────────────────────────────
    public Account withdraw(int id, double amount) {
        Account account = getAccountById(id);
        if (account.getBalance() < amount) {
            throw new IllegalArgumentException(
                    "Insufficient funds. Available balance: $"
                    + String.format("%.2f", account.getBalance()));
        }
        account.setBalance(account.getBalance() - amount);
        return account;
    }

    // ── POST transfer ─────────────────────────────────────────────────────────
    public void transfer(int fromId, int toId, double amount) {
        if (fromId == toId) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must differ.");
        }
        withdraw(fromId, amount);
        deposit(toId, amount);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    public void deleteAccount(int id) {
        Account account = getAccountById(id);

        // Remove from the customer's account list (keep model consistent)
        if (account.getCustomer() != null) {
            account.getCustomer().getAccounts().remove(account);
        }

        dataStore.getAccounts().remove(account);
    }
}
