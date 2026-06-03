package com.bank.service;

import com.bank.dto.Dtos.CreateCustomerRequest;
import com.bank.dto.Dtos.UpdateCustomerRequest;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private static final double PREMIUM_THRESHOLD = 10_000.00;

    private final CustomerRepository customerRepository;
    private final AccountRepository  accountRepository;

    public CustomerService(CustomerRepository customerRepository,
                           AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository  = accountRepository;
    }

    // ── GET all ───────────────────────────────────────────────────────────────
    // Loads all customers then attaches their accounts in one bulk query
    // (avoids N+1: one query for customers, one for all accounts, then join in memory).
    public List<Customer> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        List<Account>  allAccounts = accountRepository.findAll();

        Map<String, List<Account>> byCustomerId = allAccounts.stream()
                .collect(Collectors.groupingBy(Account::getCustomerId));

        customers.forEach(c -> {
            List<Account> accounts = byCustomerId.getOrDefault(c.getId(), List.of());
            accounts.forEach(a -> a.setCustomer(c));
            c.setAccounts(accounts);
        });
        return customers;
    }

    // ── GET by ID ─────────────────────────────────────────────────────────────
    public Customer getCustomerById(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        attachAccounts(customer);
        return customer;
    }

    // ── GET search by name ────────────────────────────────────────────────────
    public List<Customer> searchByName(String name) {
        List<Customer> customers = customerRepository.findByNameContainingIgnoreCase(name);
        customers.forEach(this::attachAccounts);
        return customers;
    }

    // ── GET premium customers ─────────────────────────────────────────────────
    public List<Customer> getPremiumCustomers() {
        return getAllCustomers().stream()
                .filter(c -> c.getTotalBalance() > PREMIUM_THRESHOLD)
                .collect(Collectors.toList());
    }

    // ── POST create ───────────────────────────────────────────────────────────
    @Transactional
    public Customer createCustomer(CreateCustomerRequest req) {
        Customer customer = new Customer(req.getName(), req.getEmail());
        return customerRepository.save(customer);
    }

    // ── PUT update ────────────────────────────────────────────────────────────
    @Transactional
    public Customer updateCustomer(String id, UpdateCustomerRequest req) {
        Customer customer = getCustomerById(id);
        if (req.getName()  != null) customer.setName(req.getName());
        if (req.getEmail() != null) customer.setEmail(req.getEmail());
        return customerRepository.save(customer);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    // Manually deletes owned accounts first (MongoDB has no foreign-key cascades).
    @Transactional
    public void deleteCustomer(String id) {
        Customer customer = getCustomerById(id);
        accountRepository.deleteAll(accountRepository.findByCustomerId(id));
        customerRepository.delete(customer);
    }

    // ── Private helper ────────────────────────────────────────────────────────
    private void attachAccounts(Customer customer) {
        List<Account> accounts = accountRepository.findByCustomerId(customer.getId());
        accounts.forEach(a -> a.setCustomer(customer));
        customer.setAccounts(accounts);
    }
}
