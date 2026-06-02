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

/**
 * AccountController — REST Layer
 *
 * Routes incoming HTTP requests to AccountService.
 *
 * Endpoint map (6 endpoints):
 *   GET    /api/accounts
 *   GET    /api/accounts/{id}
 *   GET    /api/accounts/search?name=
 *   POST   /api/accounts
 *   PUT    /api/accounts/{id}
 *   DELETE /api/accounts/{id}
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // ── 1. GET /api/accounts ──────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // ── 2. GET /api/accounts/{id} ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable int id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    // ── 3. GET /api/accounts/search?name={name} ───────────────────────────────
    @GetMapping("/search")
    public ResponseEntity<List<Account>> searchByCustomerName(@RequestParam String name) {
        return ResponseEntity.ok(accountService.searchByCustomerName(name));
    }

    // ── 4. POST /api/accounts ─────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        Account created = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── 5. PUT /api/accounts/{id} ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable int id,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(id, request));
    }

    // ── 6. DELETE /api/accounts/{id} ──────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable int id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();   // 204
    }

    // ── 7. POST /api/accounts/{id}/deposit ────────────────────────────────────
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable int id,
            @Valid @RequestBody TransactionRequest req) {
        return ResponseEntity.ok(accountService.deposit(id, req.getAmount()));
    }

    // ── 8. POST /api/accounts/{id}/withdraw ───────────────────────────────────
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable int id,
            @Valid @RequestBody TransactionRequest req) {
        return ResponseEntity.ok(accountService.withdraw(id, req.getAmount()));
    }

    // ── 9. POST /api/accounts/{id}/transfer ───────────────────────────────────
    @PostMapping("/{id}/transfer")
    public ResponseEntity<Void> transfer(
            @PathVariable int id,
            @Valid @RequestBody TransferRequest req) {
        accountService.transfer(id, req.getTargetAccountId(), req.getAmount());
        return ResponseEntity.ok().build();
    }
}
