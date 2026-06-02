package com.bank.service;

import com.bank.dto.Dtos.CreateCustomerRequest;
import com.bank.dto.Dtos.UpdateCustomerRequest;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.DataStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CustomerService — Business Logic Layer
 *
 * All customer operations live here; the controller just delegates.
 * Premium threshold: $10,000 total balance across all accounts.
 */
@Service
public class CustomerService {

    private static final double PREMIUM_THRESHOLD = 10_000.00;

    private final DataStore dataStore;

    public CustomerService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // ── GET all ───────────────────────────────────────────────────────────────
    public List<Customer> getAllCustomers() {
        return dataStore.getCustomers();
    }

    // ── GET by ID ─────────────────────────────────────────────────────────────
    public Customer getCustomerById(int id) {
        return dataStore.getCustomers().stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    // ── GET search by name (case-insensitive, partial match) ──────────────────
    public List<Customer> searchByName(String name) {
        String lower = name.toLowerCase();
        return dataStore.getCustomers().stream()
                .filter(c -> c.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // ── GET premium customers (total balance > $10,000) ───────────────────────
    public List<Customer> getPremiumCustomers() {
        return dataStore.getCustomers().stream()
                .filter(c -> c.getTotalBalance() > PREMIUM_THRESHOLD)
                .collect(Collectors.toList());
    }

    // ── POST create ───────────────────────────────────────────────────────────
    public Customer createCustomer(CreateCustomerRequest req) {
        int newId = dataStore.nextCustomerId();
        Customer customer = new Customer(newId, req.getName(), req.getEmail());
        dataStore.getCustomers().add(customer);
        return customer;
    }

    // ── PUT update ────────────────────────────────────────────────────────────
    public Customer updateCustomer(int id, UpdateCustomerRequest req) {
        Customer customer = getCustomerById(id);   // throws 404 if absent
        if (req.getName()  != null) customer.setName(req.getName());
        if (req.getEmail() != null) customer.setEmail(req.getEmail());
        return customer;
    }

    // ── DELETE — also cascades to all owned accounts ──────────────────────────
    public void deleteCustomer(int id) {
        Customer customer = getCustomerById(id);

        // Cascade: remove every account this customer owns from the global list
        List<Account> ownedAccounts = customer.getAccounts();
        dataStore.getAccounts().removeAll(ownedAccounts);

        dataStore.getCustomers().remove(customer);
    }
}
