package com.bank.service;

import com.bank.dto.Dtos.CreateAccountRequest;
import com.bank.dto.Dtos.UpdateAccountRequest;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService   customerService;

    public AccountService(AccountRepository accountRepository, CustomerService customerService) {
        this.accountRepository = accountRepository;
        this.customerService   = customerService;
    }

    // ── GET all ───────────────────────────────────────────────────────────────
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // ── GET by ID ─────────────────────────────────────────────────────────────
    public Account getAccountById(String id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    // ── GET search by customer name ───────────────────────────────────────────
    // Loads all accounts, then filters by their owner's name in Java because
    // MongoDB doesn't support cross-collection joins natively in derived queries.
    public List<Account> searchByCustomerName(String name) {
        String lower = name.toLowerCase();
        return accountRepository.findAll().stream()
                .filter(a -> {
                    Customer c = customerService.getCustomerById(a.getCustomerId());
                    return c.getName().toLowerCase().contains(lower);
                })
                .toList();
    }

    // ── POST create ───────────────────────────────────────────────────────────
    // Save with a blank account number first to get the MongoDB-generated id,
    // then write back the formatted account number derived from that id.
    @Transactional
    public Account createAccount(CreateAccountRequest req) {
        customerService.getCustomerById(req.getCustomerId()); // throws 404 if missing

        Account account = new Account(
                "",   // placeholder — updated after save
                req.getAccountType().toUpperCase(),
                req.getBalance(),
                req.getCustomerId()
        );

        Account saved = accountRepository.save(account);

        // Use total account count to produce a readable sequential number
        long count = accountRepository.count();
        saved.setAccountNumber("ACC" + String.format("%04d", 1000 + count));
        return accountRepository.save(saved);
    }

    // ── PUT update ────────────────────────────────────────────────────────────
    @Transactional
    public Account updateAccount(String id, UpdateAccountRequest req) {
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
        return accountRepository.save(account);
    }

    // ── POST deposit ──────────────────────────────────────────────────────────
    @Transactional
    public Account deposit(String id, double amount) {
        Account account = getAccountById(id);
        account.setBalance(account.getBalance() + amount);
        return accountRepository.save(account);
    }

    // ── POST withdraw ─────────────────────────────────────────────────────────
    @Transactional
    public Account withdraw(String id, double amount) {
        Account account = getAccountById(id);
        if (account.getBalance() < amount) {
            throw new IllegalArgumentException(
                    "Insufficient funds. Available balance: $"
                    + String.format("%.2f", account.getBalance()));
        }
        account.setBalance(account.getBalance() - amount);
        return accountRepository.save(account);
    }

    // ── POST transfer ─────────────────────────────────────────────────────────
    @Transactional
    public void transfer(String fromId, String toId, double amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Source and destination accounts must differ.");
        }
        withdraw(fromId, amount);
        deposit(toId, amount);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteAccount(String id) {
        Account account = getAccountById(id);
        accountRepository.delete(account);
    }
}
