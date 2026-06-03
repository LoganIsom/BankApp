package com.bank.controller;

import com.bank.dto.Dtos.CreateAccountRequest;
import com.bank.dto.Dtos.TransactionRequest;
import com.bank.dto.Dtos.TransferRequest;
import com.bank.dto.Dtos.UpdateAccountRequest;
import com.bank.model.Account;
import com.bank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // GET /api/accounts
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // GET /api/accounts/{id}
    // id is now a String (MongoDB ObjectId)
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable String id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    // GET /api/accounts/search?name=
    @GetMapping("/search")
    public ResponseEntity<List<Account>> searchByCustomerName(@RequestParam String name) {
        return ResponseEntity.ok(accountService.searchByCustomerName(name));
    }

    // POST /api/accounts
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        Account created = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/accounts/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable String id,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(id, request));
    }

    // DELETE /api/accounts/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();   // 204
    }

    // POST /api/accounts/{id}/deposit
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable String id,
            @Valid @RequestBody TransactionRequest req) {
        return ResponseEntity.ok(accountService.deposit(id, req.getAmount()));
    }

    // POST /api/accounts/{id}/withdraw
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable String id,
            @Valid @RequestBody TransactionRequest req) {
        return ResponseEntity.ok(accountService.withdraw(id, req.getAmount()));
    }

    // POST /api/accounts/{id}/transfer
    @PostMapping("/{id}/transfer")
    public ResponseEntity<Void> transfer(
            @PathVariable String id,
            @Valid @RequestBody TransferRequest req) {
        accountService.transfer(id, req.getTargetAccountId(), req.getAmount());
        return ResponseEntity.noContent().build();   // 204 — no body for void operations
    }
}
