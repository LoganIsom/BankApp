package com.bank.controller;

import com.bank.dto.Dtos.CreateCustomerRequest;
import com.bank.dto.Dtos.UpdateCustomerRequest;
import com.bank.model.Customer;
import com.bank.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CustomerController — REST Layer
 *
 * Routes incoming HTTP requests to CustomerService.
 * Returns correct status codes per the project brief:
 *   200 OK      — successful reads / updates
 *   201 Created — successful POST
 *   204 No Content — successful DELETE
 *   404 Not Found  — handled by GlobalExceptionHandler
 *
 * Endpoint map (7 endpoints):
 *   GET    /api/customers
 *   GET    /api/customers/{id}
 *   GET    /api/customers/search?name=
 *   GET    /api/customers/premium
 *   POST   /api/customers
 *   PUT    /api/customers/{id}
 *   DELETE /api/customers/{id}
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // ── 1. GET /api/customers ─────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // ── 2. GET /api/customers/{id} ────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable int id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // ── 3. GET /api/customers/search?name={name} ──────────────────────────────
    //    NOTE: must be declared BEFORE /{id} in source to avoid Spring ambiguity;
    //    "/search" is a fixed path segment so Spring resolves it correctly.
    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(customerService.searchByName(name));
    }

    // ── 4. GET /api/customers/premium ─────────────────────────────────────────
    @GetMapping("/premium")
    public ResponseEntity<List<Customer>> getPremiumCustomers() {
        return ResponseEntity.ok(customerService.getPremiumCustomers());
    }

    // ── 5. POST /api/customers ────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Customer> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        Customer created = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── 6. PUT /api/customers/{id} ────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable int id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    // ── 7. DELETE /api/customers/{id} ─────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable int id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();   // 204
    }
}
